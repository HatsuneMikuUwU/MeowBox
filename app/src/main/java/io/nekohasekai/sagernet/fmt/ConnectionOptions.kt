package io.nekohasekai.sagernet.fmt

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import moe.matsuri.nb4a.utils.JsonUtil

/** sing-box 1.14/1.15 connection defaults (UDP timeout, native TLS fragmentation); explicit profile values win. */
object ConnectionOptions {

    @JvmStatic
    fun apply(
        config: String,
        udpSeconds: Int,
        fragmentMode: String?,
        fragmentDelayMs: Int,
    ): String {
        val safeUdp = udpSeconds.coerceIn(0, 86400)
        val safeDelay = fragmentDelayMs.coerceIn(1, 1000)
        val mode = if (fragmentMode in setOf("off", "record", "packet")) fragmentMode!! else "off"

        val root = (JsonUtil.parseJsonObject(config) ?: return config).toMutableMap()

        val inboundsEl = root["inbounds"] as? JsonArray
        if (safeUdp > 0 && inboundsEl != null) {
            val updated = inboundsEl.map { element ->
                val inbound = element as? JsonObject ?: return@map element
                val type = (inbound["type"] as? JsonPrimitive)?.content
                if (type in setOf("tun", "mixed", "socks") && !inbound.containsKey("udp_timeout")) {
                    val m = inbound.toMutableMap()
                    m["udp_timeout"] = JsonPrimitive("${safeUdp}s")
                    JsonObject(m)
                } else {
                    element
                }
            }
            root["inbounds"] = JsonArray(updated)
        }

        val outboundsEl = root["outbounds"] as? JsonArray
        if (mode != "off" && outboundsEl != null) {
            val tlsTypes = setOf("vmess", "vless", "trojan", "anytls", "http", "shadowtls")
            val updated = outboundsEl.map { element ->
                val outbound = element as? JsonObject ?: return@map element
                val type = (outbound["type"] as? JsonPrimitive)?.content ?: return@map element
                val tls = outbound["tls"] as? JsonObject ?: return@map element
                if (type !in tlsTypes) return@map element
                val enabled = (tls["enabled"] as? JsonPrimitive)?.booleanOrNull == true
                if (enabled && !tls.containsKey("fragment") && !tls.containsKey("record_fragment")) {
                    val tlsMut = tls.toMutableMap()
                    tlsMut[if (mode == "record") "record_fragment" else "fragment"] = JsonPrimitive(true)
                    if (mode == "packet") {
                        tlsMut["fragment_fallback_delay"] = JsonPrimitive("${safeDelay}ms")
                    }
                    val outMut = outbound.toMutableMap()
                    outMut["tls"] = JsonObject(tlsMut)
                    JsonObject(outMut)
                } else {
                    element
                }
            }
            root["outbounds"] = JsonArray(updated)
        }

        return JsonUtil.compactJson.encodeToString(JsonObject.serializer(), JsonObject(root))
    }
}
