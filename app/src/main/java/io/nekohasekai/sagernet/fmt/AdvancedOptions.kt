package io.nekohasekai.sagernet.fmt

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import moe.matsuri.nb4a.utils.JsonUtil
import java.net.InetAddress

/** sing-box 1.14/1.15 advanced DNS, inbound, TLS, and cache_file options applied before core migration. */
object AdvancedOptions {

    class Settings {
        @JvmField var dnsCache: Boolean = true
        @JvmField var optimistic: Boolean = false
        @JvmField var blockAAAA: Boolean = false
        @JvmField var blockHttps: Boolean = false
        @JvmField var systemHosts: Boolean = false
        @JvmField var cacheFile: Boolean = false
        @JvmField var dnsTimeout: Int = 10
        @JvmField var dnsCapacity: Int = 4096
        @JvmField var bootstrap: String = ""
        @JvmField var cachePath: String = ""
        @JvmField var cacheId: String = ""
        @JvmField var fingerprint: String = ""
        @JvmField var tunDnsMode: String = ""
        @JvmField var tlsCertSha256: String = ""
        @JvmField var optimisticTimeout: String = ""
    }

    @JvmStatic
    fun validateIp(value: String) {
        try {
            if (!value.matches(Regex("[0-9]+\\.[0-9]+\\.[0-9]+\\.[0-9]+")) &&
                !(value.contains(":") && value.matches(Regex("[0-9a-fA-F:.]+")))
            ) {
                throw IllegalArgumentException("A numeric IP address is required")
            }
            if (!value.contains(":")) {
                for (part in value.split(".")) {
                    if (part.toInt() > 255 || part.length > 3) {
                        throw IllegalArgumentException("Invalid IPv4 address")
                    }
                }
            }
            InetAddress.getByName(value)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid IP address: $value")
        }
    }

    @JvmStatic
    fun apply(config: String, options: Settings): String {
        val root = (JsonUtil.parseJsonObject(config) ?: return config).toMutableMap()

        val dnsEl = root["dns"] as? JsonObject
        if (dnsEl != null) {
            val timeout = options.dnsTimeout.coerceIn(1, 60)
            val capacity = options.dnsCapacity.coerceIn(1024, 65536)
            val dns = dnsEl.toMutableMap()
            dns["disable_cache"] = JsonPrimitive(!options.dnsCache)
            if (options.optimistic && options.dnsCache) {
                val opt = LinkedHashMap<String, JsonElement>()
                opt["enabled"] = JsonPrimitive(true)
                if (options.optimisticTimeout.isNotBlank()) {
                    opt["timeout"] = JsonPrimitive(options.optimisticTimeout.trim())
                }
                dns["optimistic"] = JsonObject(opt)
                dns.remove("disable_expire")
            } else {
                dns.remove("optimistic")
            }
            dns["cache_capacity"] = JsonPrimitive(capacity)
            dns["timeout"] = JsonPrimitive("${timeout}s")

            val servers = ((dns["servers"] as? JsonArray)?.toMutableList() ?: mutableListOf())
            if (options.bootstrap.isNotBlank()) {
                val cleanBootstrap = options.bootstrap.trim()
                validateIp(cleanBootstrap)
                val bootstrap = JsonObject(
                    mapOf(
                        "type" to JsonPrimitive("udp"),
                        "tag" to JsonPrimitive("meowbox-bootstrap"),
                        "server" to JsonPrimitive(cleanBootstrap),
                    )
                )
                servers.add(bootstrap)
                for (i in servers.indices) {
                    val server = servers[i] as? JsonObject ?: continue
                    val tag = (server["tag"] as? JsonPrimitive)?.content
                    if (tag == "dns-direct") {
                        val updated = server.toMutableMap()
                        updated["address_resolver"] = JsonPrimitive("meowbox-bootstrap")
                        servers[i] = JsonObject(updated)
                    }
                }
            }

            val rules = mutableListOf<JsonElement>()
            if (options.blockAAAA || options.blockHttps) {
                val types = mutableListOf<JsonElement>()
                if (options.blockAAAA) types.add(JsonPrimitive("AAAA"))
                if (options.blockHttps) {
                    types.add(JsonPrimitive("SVCB"))
                    types.add(JsonPrimitive("HTTPS"))
                }
                rules.add(
                    JsonObject(
                        mapOf(
                            "query_type" to JsonArray(types),
                            "action" to JsonPrimitive("predefined"),
                            "rcode" to JsonPrimitive("NOERROR"),
                        )
                    )
                )
            }
            if (options.systemHosts) {
                servers.add(
                    JsonObject(
                        mapOf(
                            "type" to JsonPrimitive("hosts"),
                            "tag" to JsonPrimitive("meowbox-system-hosts"),
                            "path" to JsonArray(listOf(JsonPrimitive("/system/etc/hosts"))),
                        )
                    )
                )
                rules.add(
                    JsonObject(
                        mapOf(
                            "preferred_by" to JsonPrimitive("meowbox-system-hosts"),
                            "action" to JsonPrimitive("route"),
                            "server" to JsonPrimitive("meowbox-system-hosts"),
                        )
                    )
                )
            }
            (dns["rules"] as? JsonArray)?.let { rules.addAll(it) }
            dns["servers"] = JsonArray(servers)
            dns["rules"] = JsonArray(rules)
            root["dns"] = JsonObject(dns)
        }

        // TUN DNS mode (sing-box 1.14+ / 1.15-alpha)
        val inboundsEl = root["inbounds"] as? JsonArray
        if (options.tunDnsMode.isNotBlank() && inboundsEl != null) {
            val updatedInbounds = inboundsEl.map { item ->
                val inbound = item as? JsonObject ?: return@map item
                val type = (inbound["type"] as? JsonPrimitive)?.content
                if (type == "tun") {
                    val m = inbound.toMutableMap()
                    m["dns_mode"] = JsonPrimitive(options.tunDnsMode.trim())
                    JsonObject(m)
                } else {
                    item
                }
            }
            root["inbounds"] = JsonArray(updatedInbounds)
        }

        // Default uTLS fingerprint & sing-box 1.15-alpha TLS leaf certificate SHA-256 pinning
        val hasFingerprint = options.fingerprint.isNotBlank()
        val hasCertPin = options.tlsCertSha256.isNotBlank()
        val outboundsEl = root["outbounds"] as? JsonArray
        if ((hasFingerprint || hasCertPin) && outboundsEl != null) {
            val tlsTypes = setOf("vmess", "vless", "trojan", "anytls", "http", "hysteria2", "tuic")
            val utlsTypes = setOf("vmess", "vless", "trojan", "anytls", "http")
            val updatedOutbounds = outboundsEl.map { element ->
                val out = element as? JsonObject ?: return@map element
                val type = (out["type"] as? JsonPrimitive)?.content ?: return@map element
                val tls = out["tls"] as? JsonObject ?: return@map element
                if (type !in tlsTypes) return@map element
                val enabled = (tls["enabled"] as? JsonPrimitive)?.booleanOrNull == true
                if (!enabled) return@map element
                val tlsMut = tls.toMutableMap()
                if (hasFingerprint && !tlsMut.containsKey("utls") && type in utlsTypes) {
                    tlsMut["utls"] = JsonObject(
                        mapOf(
                            "enabled" to JsonPrimitive(true),
                            "fingerprint" to JsonPrimitive(options.fingerprint.trim()),
                        )
                    )
                }
                if (hasCertPin && !tlsMut.containsKey("certificate_sha256")) {
                    tlsMut["certificate_sha256"] = JsonPrimitive(options.tlsCertSha256.trim())
                }
                val outMut = out.toMutableMap()
                outMut["tls"] = JsonObject(tlsMut)
                JsonObject(outMut)
            }
            root["outbounds"] = JsonArray(updatedOutbounds)
        }

        // Persistent core cache file for remote rule-sets & FakeIP
        if (options.cacheFile && options.cachePath.isNotBlank()) {
            val experimental = (root["experimental"] as? JsonObject)?.toMutableMap() ?: LinkedHashMap()
            if (!experimental.containsKey("cache_file")) {
                val cache = LinkedHashMap<String, JsonElement>()
                cache["enabled"] = JsonPrimitive(true)
                cache["path"] = JsonPrimitive(options.cachePath)
                if (options.cacheId.isNotBlank()) {
                    cache["cache_id"] = JsonPrimitive(options.cacheId)
                }
                cache["store_fakeip"] = JsonPrimitive(true)
                experimental["cache_file"] = JsonObject(cache)
            }
            root["experimental"] = JsonObject(experimental)
        }

        return JsonUtil.compactJson.encodeToString(JsonObject.serializer(), JsonObject(root))
    }
}
