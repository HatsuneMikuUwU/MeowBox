package io.nekohasekai.sagernet.mihomo

import android.util.Base64
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.nekohasekai.sagernet.IPv6Mode
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.LOCALHOST
import io.nekohasekai.sagernet.fmt.direct.DirectBean
import io.nekohasekai.sagernet.fmt.http.HttpBean
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.fmt.masque.MASQUEBean
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.fmt.snell.SnellBean
import io.nekohasekai.sagernet.fmt.socks.SOCKSBean
import io.nekohasekai.sagernet.fmt.ssh.SSHBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.trusttunnel.TrustTunnelBean
import io.nekohasekai.sagernet.fmt.tuic.TuicBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.ktx.isIpAddress
import java.net.IDN
import moe.matsuri.nb4a.plugin.Plugins
import moe.matsuri.nb4a.proxy.anytls.AnyTLSBean
import moe.matsuri.nb4a.proxy.config.ConfigBean

/**
 * Mihomo (Clash Meta) configuration builder so supported MeowBox protocols can run via the
 * standalone/external Mihomo plugin (`libmihomo.so`) bridged behind sing-box.
 *
 * Mihomo parses YAML 1.2, so strict JSON emitted by Gson is natively accepted without YAML
 * escaping/indentation pitfalls.
 */
object MihomoConfigBuilder {

    const val PLUGIN_ID = "mihomo-plugin"

    private val prettyGson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    fun isMihomoPluginInstalled(): Boolean = runCatching {
        Plugins.getPluginExternal(PLUGIN_ID) != null
    }.getOrDefault(false)

    fun isAnyProtocolUsingMihomo(): Boolean = DataStore.providerVless == 2 ||
        DataStore.providerVmess == 2 ||
        DataStore.providerTrojan == 2 ||
        DataStore.providerShadowsocks == 2 ||
        DataStore.providerSocks == 2 ||
        DataStore.providerHttp == 2 ||
        DataStore.providerWireguard == 2 ||
        DataStore.providerHysteria2 == 3 ||
        DataStore.providerMasque == 2 ||
        DataStore.providerTuic == 1 ||
        DataStore.providerAnytls == 1 ||
        DataStore.providerSsh == 1 ||
        DataStore.providerSnell == 1 ||
        DataStore.providerTrusttunnel == 1

    fun isBeanProtocolUsingMihomo(bean: AbstractBean): Boolean = when (bean) {
        is VMessBean -> if (bean.isVLESS) DataStore.providerVless == 2 else DataStore.providerVmess == 2
        is TrojanBean -> DataStore.providerTrojan == 2
        is ShadowsocksBean -> DataStore.providerShadowsocks == 2
        is SOCKSBean -> DataStore.providerSocks == 2
        is HttpBean -> DataStore.providerHttp == 2
        is WireGuardBean -> DataStore.providerWireguard == 2
        is HysteriaBean -> bean.protocolVersion == 2 && DataStore.providerHysteria2 == 3
        is MASQUEBean -> DataStore.providerMasque == 2
        is TuicBean -> DataStore.providerTuic == 1
        is AnyTLSBean -> DataStore.providerAnytls == 1
        is SSHBean -> DataStore.providerSsh == 1
        is SnellBean -> DataStore.providerSnell == 1
        is TrustTunnelBean -> DataStore.providerTrusttunnel == 1
        else -> false
    }

    fun isProtocolSupported(entity: ProxyEntity): Boolean = when (entity.type) {
        ProxyEntity.TYPE_VMESS,
        ProxyEntity.TYPE_TROJAN,
        ProxyEntity.TYPE_SS,
        ProxyEntity.TYPE_SOCKS,
        ProxyEntity.TYPE_HTTP,
        ProxyEntity.TYPE_WG,
        ProxyEntity.TYPE_MASQUE,
        ProxyEntity.TYPE_TUIC,
        ProxyEntity.TYPE_ANYTLS,
        ProxyEntity.TYPE_SSH,
        ProxyEntity.TYPE_SNELL,
        ProxyEntity.TYPE_TRUST_TUNNEL,
        ProxyEntity.TYPE_DIRECT,
        -> true

        ProxyEntity.TYPE_HYSTERIA -> entity.hysteriaBean?.protocolVersion == 2

        ProxyEntity.TYPE_CONFIG -> entity.configBean?.core == 2

        else -> false
    }

    fun shouldUseMihomoPlugin(entity: ProxyEntity): Boolean {
        if (!isProtocolSupported(entity)) return false
        return when (entity.type) {
            ProxyEntity.TYPE_VMESS -> if (entity.vmessBean?.isVLESS == true) {
                DataStore.providerVless == 2
            } else {
                DataStore.providerVmess == 2
            }

            ProxyEntity.TYPE_TROJAN -> DataStore.providerTrojan == 2

            ProxyEntity.TYPE_SS -> DataStore.providerShadowsocks == 2

            ProxyEntity.TYPE_SOCKS -> DataStore.providerSocks == 2

            ProxyEntity.TYPE_HTTP -> DataStore.providerHttp == 2

            ProxyEntity.TYPE_WG -> DataStore.providerWireguard == 2

            ProxyEntity.TYPE_HYSTERIA -> entity.hysteriaBean?.protocolVersion == 2 && DataStore.providerHysteria2 == 3

            ProxyEntity.TYPE_MASQUE -> DataStore.providerMasque == 2

            ProxyEntity.TYPE_TUIC -> DataStore.providerTuic == 1

            ProxyEntity.TYPE_ANYTLS -> DataStore.providerAnytls == 1

            ProxyEntity.TYPE_SSH -> DataStore.providerSsh == 1

            ProxyEntity.TYPE_SNELL -> DataStore.providerSnell == 1

            ProxyEntity.TYPE_TRUST_TUNNEL -> DataStore.providerTrusttunnel == 1

            ProxyEntity.TYPE_CONFIG -> entity.configBean?.core == 2

            else -> false
        }
    }

    /**
     * Builds a minimal Mihomo JSON/YAML configuration with a local SOCKS5 inbound on [localPort]
     * bridged from sing-box and a single `"proxy"` outbound built from [bean].
     */
    fun buildConfig(bean: AbstractBean, localPort: Int): String {
        if (bean is ConfigBean) {
            return buildCustomConfig(bean, localPort)
        }
        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val root = JsonObject().apply {
            addProperty("socks-port", localPort)
            addProperty("bind-address", LOCALHOST)
            addProperty("allow-lan", false)
            addProperty("mode", "rule")
            addProperty("log-level", DataStore.mihomoLogLevel.ifBlank { mapLogLevel(DataStore.logLevel) })
            addProperty("ipv6", ipv6Enabled)
            addProperty("unified-delay", DataStore.mihomoUnifiedDelay)
            addProperty("tcp-concurrent", DataStore.mihomoTcpConcurrent)
            addProperty("find-process-mode", DataStore.mihomoFindProcessMode.ifBlank { "off" })
            DataStore.mihomoGlobalClientFingerprint.trim().takeIf { it.isNotEmpty() }?.let {
                addProperty("global-client-fingerprint", it)
            }
            addProperty("disable-keep-alive", DataStore.mihomoDisableKeepAlive)
            if (!DataStore.mihomoDisableKeepAlive) {
                (DataStore.mihomoKeepAliveIdle.trim().toIntOrNull() ?: 15).coerceAtLeast(1).let {
                    addProperty("keep-alive-idle", it)
                }
                (DataStore.mihomoKeepAliveInterval.trim().toIntOrNull() ?: 15).coerceAtLeast(1).let {
                    addProperty("keep-alive-interval", it)
                }
            }
            if (DataStore.mihomoInboundTfo) addProperty("inbound-tfo", true)
            if (DataStore.mihomoInboundMptcp) addProperty("inbound-mptcp", true)
            if (DataStore.mihomoSnifferEnabled) {
                add(
                    "sniffer",
                    JsonObject().apply {
                        addProperty("enable", true)
                        addProperty("override-destination", DataStore.mihomoSnifferOverrideDest)
                    },
                )
            }
            addProperty("geodata-mode", false)
            addProperty("geo-auto-update", false)
            addProperty("external-controller", "")
            add(
                "dns",
                JsonObject().apply {
                    addProperty("enable", true)
                    addProperty("ipv6", ipv6Enabled)
                    add(
                        "nameserver",
                        JsonArray().apply {
                            add("1.1.1.1")
                            add("8.8.8.8")
                        },
                    )
                },
            )
            add(
                "proxies",
                JsonArray().apply {
                    add(buildProxy(bean, "proxy"))
                },
            )
            add(
                "rules",
                JsonArray().apply {
                    add("MATCH,proxy")
                },
            )
        }
        return prettyGson.toJson(root)
    }

    /**
     * Exports a standalone Mihomo (Clash Meta) configuration using the real serverAddress/serverPort.
     */
    private fun buildCustomConfig(bean: ConfigBean, localPort: Int): String {
        val raw = bean.config.orEmpty().trim()
        if (raw.isEmpty()) {
            throw IllegalArgumentException("Empty Mihomo configuration")
        }

        if (bean.type == 1) {
            val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
            if (raw.startsWith("{")) {
                val proxyObj = parseJsonObjectSafe(raw)
                    ?: throw IllegalArgumentException("Invalid Mihomo proxy JSON")
                val proxyName = proxyObj.get("name")?.asString?.takeIf { it.isNotBlank() } ?: "proxy"
                proxyObj.addProperty("name", proxyName)
                val root = JsonObject().apply {
                    addProperty("socks-port", localPort)
                    addProperty("bind-address", LOCALHOST)
                    addProperty("allow-lan", false)
                    addProperty("mode", "rule")
                    addProperty("log-level", DataStore.mihomoLogLevel.ifBlank { "warning" })
                    addProperty("ipv6", ipv6Enabled)
                    addProperty("geodata-mode", false)
                    addProperty("geo-auto-update", false)
                    addProperty("external-controller", "")
                    add(
                        "dns",
                        JsonObject().apply {
                            addProperty("enable", true)
                            addProperty("ipv6", ipv6Enabled)
                            add(
                                "nameserver",
                                JsonArray().apply {
                                    add("1.1.1.1")
                                    add("8.8.8.8")
                                },
                            )
                        },
                    )
                    add("proxies", JsonArray().apply { add(proxyObj) })
                    add("rules", JsonArray().apply { add("MATCH,$proxyName") })
                }
                return prettyGson.toJson(root)
            } else {
                val proxyName = raw.lineSequence()
                    .map { it.trim().removePrefix("-").trim() }
                    .firstOrNull { it.startsWith("name:") }
                    ?.substringAfter(":")
                    ?.substringBefore("#")
                    ?.trim()
                    ?.trim('"', '\'')
                    ?.ifEmpty { null }
                    ?: "proxy"
                val indentedProxy = raw.lines().mapIndexed { idx, line ->
                    val stripped = if (idx == 0) line.trimStart().removePrefix("-").trimStart() else line
                    if (idx == 0) "  - $stripped" else "    $stripped"
                }.joinToString("\n")
                return buildString {
                    appendLine("socks-port: $localPort")
                    appendLine("bind-address: $LOCALHOST")
                    appendLine("allow-lan: false")
                    appendLine("mode: rule")
                    appendLine("log-level: ${DataStore.mihomoLogLevel.ifBlank { "warning" }}")
                    appendLine("ipv6: $ipv6Enabled")
                    appendLine("geodata-mode: false")
                    appendLine("geo-auto-update: false")
                    appendLine("dns:")
                    appendLine("  enable: true")
                    appendLine("  ipv6: $ipv6Enabled")
                    appendLine("  nameserver:")
                    appendLine("    - 1.1.1.1")
                    appendLine("    - 8.8.8.8")
                    appendLine("proxies:")
                    appendLine(indentedProxy)
                    appendLine("rules:")
                    appendLine("  - MATCH,$proxyName")
                }
            }
        }

        if (raw.startsWith("{")) {
            val root = parseJsonObjectSafe(raw)
                ?: throw IllegalArgumentException("Invalid Mihomo JSON configuration")
            root.addProperty("socks-port", localPort)
            root.addProperty("bind-address", LOCALHOST)
            root.addProperty("allow-lan", false)
            root.remove("port")
            root.remove("mixed-port")
            root.remove("redir-port")
            root.remove("tproxy-port")
            root.get("tun")?.takeIf { it.isJsonObject }?.asJsonObject?.addProperty("enable", false)
            return prettyGson.toJson(root)
        }

        val stripTopKeys = setOf("socks-port", "mixed-port", "port", "redir-port", "tproxy-port", "bind-address", "allow-lan")
        val outLines = ArrayList<String>()
        outLines.add("socks-port: $localPort")
        outLines.add("bind-address: $LOCALHOST")
        outLines.add("allow-lan: false")

        var inTunBlock = false
        for (line in raw.lines()) {
            val isTopLevel = line.isNotEmpty() && !line[0].isWhitespace() && !line.startsWith("#")
            if (isTopLevel) {
                val key = line.substringBefore(':').trim()
                inTunBlock = (key == "tun")
                if (key in stripTopKeys) continue
                outLines.add(line)
            } else if (inTunBlock && line.trimStart().startsWith("enable:")) {
                val indent = line.takeWhile { it.isWhitespace() }
                outLines.add("${indent}enable: false")
            } else {
                outLines.add(line)
            }
        }
        return outLines.joinToString("\n")
    }

    fun exportMihomoConfig(entity: ProxyEntity): String {
        entity.configBean?.let { return it.config.orEmpty() }
        val bean = entity.requireBean().clone()
        bean.finalAddress = bean.serverAddress
        bean.finalPort = bean.serverPort ?: 443
        val proxyName = entity.displayName().ifBlank { "proxy" }
        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE

        val root = JsonObject().apply {
            addProperty("mixed-port", 7890)
            addProperty("bind-address", LOCALHOST)
            addProperty("allow-lan", false)
            addProperty("mode", "rule")
            addProperty("log-level", DataStore.mihomoLogLevel.ifBlank { mapLogLevel(DataStore.logLevel) })
            addProperty("ipv6", ipv6Enabled)
            addProperty("unified-delay", DataStore.mihomoUnifiedDelay)
            addProperty("tcp-concurrent", DataStore.mihomoTcpConcurrent)
            DataStore.mihomoGlobalClientFingerprint.trim().takeIf { it.isNotEmpty() }?.let {
                addProperty("global-client-fingerprint", it)
            }
            add(
                "proxies",
                JsonArray().apply {
                    add(buildProxy(bean, proxyName))
                },
            )
            add(
                "rules",
                JsonArray().apply {
                    add("MATCH,$proxyName")
                },
            )
        }
        return prettyGson.toJson(root)
    }

    private fun mapLogLevel(level: Int): String = when {
        level >= 5 -> "debug"
        level == 4 -> "info"
        level == 3 -> "warning"
        level == 2 -> "error"
        else -> "silent"
    }

    private fun toIdnHost(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.isIpAddress()) return trimmed
        return runCatching { IDN.toASCII(trimmed) }.getOrDefault(trimmed)
    }

    private fun targetAddress(bean: AbstractBean): String = toIdnHost(bean.finalAddress?.takeIf { it.isNotBlank() } ?: bean.serverAddress.orEmpty())

    private fun targetPort(bean: AbstractBean): Int = if (bean.finalPort > 0) bean.finalPort else (bean.serverPort ?: 443)

    private fun buildProxy(bean: AbstractBean, name: String): JsonObject {
        val proxy = when (bean) {
            is VMessBean -> if (bean.isVLESS) buildVless(bean) else buildVmess(bean)
            is TrojanBean -> buildTrojan(bean)
            is ShadowsocksBean -> buildShadowsocks(bean)
            is SOCKSBean -> buildSocks5(bean)
            is HttpBean -> buildHttp(bean)
            is WireGuardBean -> buildWireGuard(bean)
            is HysteriaBean -> buildHysteria2(bean)
            is MASQUEBean -> buildMasque(bean)
            is TuicBean -> buildTuic(bean)
            is AnyTLSBean -> buildAnyTls(bean)
            is SSHBean -> buildSsh(bean)
            is SnellBean -> buildSnell(bean)
            is TrustTunnelBean -> buildTrustTunnel(bean)
            is DirectBean -> JsonObject().apply { addProperty("type", "direct") }
            else -> throw IllegalArgumentException("Unsupported Mihomo protocol: ${bean.javaClass.simpleName}")
        }
        proxy.addProperty("name", name)
        applySingMux(proxy, bean)
        return proxy
    }

    private fun buildVless(bean: VMessBean): JsonObject = JsonObject().apply {
        addProperty("type", "vless")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("uuid", bean.uuid.orEmpty())
        addProperty("udp", true)
        bean.encryption?.trim()?.takeIf { it.isNotEmpty() && it != "none" }?.let {
            addProperty("flow", it)
        }
        bean.vlessEncryption?.trim()?.takeIf { it.isNotEmpty() && it != "none" }?.let {
            addProperty("encryption", it)
        }
        if (bean.packetEncoding == 1) {
            addProperty("packet-encoding", "packetaddr")
        } else if (bean.packetEncoding == 2) {
            addProperty("packet-encoding", "xudp")
        }

        val sniExt = populateTransport(this, bean, allowXhttp = true)
        populateTls(this, bean, sniExt, sniKey = "servername")
    }

    private fun buildVmess(bean: VMessBean): JsonObject = JsonObject().apply {
        addProperty("type", "vmess")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("uuid", bean.uuid.orEmpty())
        addProperty("alterId", bean.alterId ?: 0)
        addProperty("cipher", bean.encryption?.takeIf { it.isNotBlank() } ?: "auto")
        addProperty("udp", true)
        if (bean.packetEncoding == 1) {
            addProperty("packet-encoding", "packetaddr")
        } else if (bean.packetEncoding == 2) {
            addProperty("packet-encoding", "xudp")
        }

        val sniExt = populateTransport(this, bean, allowXhttp = false)
        populateTls(this, bean, sniExt, sniKey = "servername")
    }

    private fun buildTrojan(bean: TrojanBean): JsonObject = JsonObject().apply {
        addProperty("type", "trojan")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("password", bean.password.orEmpty())
        addProperty("udp", true)

        val sniExt = populateTransport(this, bean, allowXhttp = false)
        populateTls(this, bean, sniExt, sniKey = "sni", forceTls = true)
    }

    private fun buildShadowsocks(bean: ShadowsocksBean): JsonObject = JsonObject().apply {
        addProperty("type", "ss")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("password", bean.password.orEmpty())
        addProperty("cipher", bean.method?.takeIf { it.isNotBlank() } ?: "aes-256-gcm")
        addProperty("udp", true)
        if (bean.sUoT == true) {
            addProperty("udp-over-tcp", true)
        }
        bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("client-fingerprint", it)
        }
    }

    private fun buildSocks5(bean: SOCKSBean): JsonObject = JsonObject().apply {
        addProperty("type", "socks5")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("udp", true)
        if (!bean.username.isNullOrBlank()) {
            addProperty("username", bean.username)
            addProperty("password", bean.password.orEmpty())
        }
    }

    private fun buildHttp(bean: HttpBean): JsonObject = JsonObject().apply {
        addProperty("type", "http")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        if (!bean.username.isNullOrBlank()) {
            addProperty("username", bean.username)
            addProperty("password", bean.password.orEmpty())
        }
        bean.headers?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
            val headersObj = parseJsonObjectSafe(raw) ?: JsonObject().apply {
                for (line in raw.lines()) {
                    val idx = line.indexOf(':')
                    if (idx > 0) {
                        val k = line.substring(0, idx).trim()
                        val v = line.substring(idx + 1).trim()
                        if (k.isNotEmpty()) addProperty(k, v)
                    }
                }
            }
            if (headersObj.size() > 0) add("headers", headersObj)
        }
        if (bean.security == "tls") {
            populateTls(this, bean, null, sniKey = "sni")
        }
    }

    private fun buildWireGuard(bean: WireGuardBean): JsonObject = JsonObject().apply {
        addProperty("type", "wireguard")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("private-key", bean.privateKey.orEmpty())
        addProperty("public-key", bean.peerPublicKey.orEmpty())
        bean.peerPreSharedKey?.takeIf { it.isNotBlank() }?.let {
            addProperty("pre-shared-key", it)
        }
        addProperty("udp", true)
        addProperty("mtu", bean.mtu?.takeIf { it > 0 } ?: 1420)
        bean.persistentKeepaliveInterval?.takeIf { it > 0 }?.let {
            addProperty("persistent-keepalive", it)
        }
        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val rawAddresses = bean.localAddress
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        rawAddresses.firstOrNull { !it.contains(":") }?.substringBefore("/")?.let {
            addProperty("ip", it)
        }
        if (ipv6Enabled) {
            rawAddresses.firstOrNull { it.contains(":") }?.substringBefore("/")?.let {
                addProperty("ipv6", it)
            }
        }
        parseWireGuardReservedBytes(bean.reserved)?.let { bytes ->
            add("reserved", JsonArray().apply { bytes.forEach { add(it) } })
        }
        bean.allowedIPs?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.takeIf { it.isNotEmpty() }?.let { ips ->
            add("allowed-ips", JsonArray().apply { ips.forEach { add(it) } })
        }
        val rawDns = bean.remoteDNS?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }
        if (!rawDns.isNullOrEmpty()) {
            addProperty("remote-dns-resolve", true)
            add("dns", JsonArray().apply { rawDns.forEach { add(it) } })
        }
    }

    private fun buildHysteria2(bean: HysteriaBean): JsonObject = JsonObject().apply {
        addProperty("type", "hysteria2")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("password", bean.authPayload.orEmpty())
        if (targetAddress(bean) != LOCALHOST) {
            bean.serverPorts?.trim()?.takeIf { it.contains("-") || it.contains(",") }?.let {
                addProperty("ports", it)
                bean.hopInterval?.takeIf { h -> h >= 5 }?.let { h ->
                    addProperty("hop-interval", h.toString())
                }
            }
        }
        val upMbps = bean.uploadMbps?.takeIf { it > 0 } ?: DataStore.uploadSpeed.takeIf { it > 0 }
        val downMbps = bean.downloadMbps?.takeIf { it > 0 } ?: DataStore.downloadSpeed.takeIf { it > 0 }
        if (upMbps != null) addProperty("up", "$upMbps Mbps")
        if (downMbps != null) addProperty("down", "$downMbps Mbps")
        if (!bean.obfuscation.isNullOrBlank() && !bean.obfsType.equals("none", ignoreCase = true)) {
            addProperty("obfs", "salamander")
            addProperty("obfs-password", bean.obfuscation)
            if (bean.obfsType.equals("gecko", ignoreCase = true) ||
                (bean.obfsMinPacketSize ?: 0) > 0 || (bean.obfsMaxPacketSize ?: 0) > 0
            ) {
                val minP = (bean.obfsMinPacketSize?.takeIf { it > 0 } ?: 512).coerceIn(1, 2048)
                val maxP = (bean.obfsMaxPacketSize?.takeIf { it > 0 } ?: 1200).coerceIn(minP, 2048)
                addProperty("obfs-min-packet-size", minP)
                addProperty("obfs-max-packet-size", maxP)
            }
        }
        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
        if (!sni.isNullOrBlank()) addProperty("sni", sni)
        addAlpn(this, bean.alpn)
        if (bean.allowInsecure == true || DataStore.globalAllowInsecure) {
            addProperty("skip-cert-verify", true)
        }
        bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("fingerprint", it)
        }
        bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("name-cert-verify", it)
        }
        bean.bbrProfile?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("bbr-profile", it)
        }
        if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
            add(
                "ech-opts",
                JsonObject().apply {
                    addProperty("enable", true)
                    addProperty("config", bean.echConfig.trim())
                },
            )
        }
        bean.streamReceiveWindow?.takeIf { it > 0 }?.let { addProperty("initial-stream-receive-window", it) }
        bean.connectionReceiveWindow?.takeIf { it > 0 }?.let { addProperty("initial-connection-receive-window", it) }
    }

    private fun buildMasque(bean: MASQUEBean): JsonObject = JsonObject().apply {
        addProperty("type", "masque")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("udp", true)
        addProperty("private-key", bean.warpPrivateKey.orEmpty())
        addProperty("public-key", bean.warpPublicKey.orEmpty())
        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val rawAddresses = bean.localAddress
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        rawAddresses.firstOrNull { !it.contains(":") }?.substringBefore("/")?.let {
            addProperty("ip", it)
        }
        if (ipv6Enabled) {
            rawAddresses.firstOrNull { it.contains(":") }?.substringBefore("/")?.let {
                addProperty("ipv6", it)
            }
        }
        bean.path?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("uri", it) }
        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
        if (!sni.isNullOrBlank()) addProperty("sni", sni)
        bean.mtu?.takeIf { it > 0 }?.let { addProperty("mtu", it) }
        if (bean.allowInsecure == true || DataStore.globalAllowInsecure) {
            addProperty("skip-cert-verify", true)
        }
        val rawDns = bean.remoteDNS?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }
        if (!rawDns.isNullOrEmpty()) {
            addProperty("remote-dns-resolve", true)
            add("dns", JsonArray().apply { rawDns.forEach { add(it) } })
        }
    }

    private fun buildTuic(bean: TuicBean): JsonObject = JsonObject().apply {
        addProperty("type", "tuic")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        if (!bean.uuid.isNullOrBlank()) {
            addProperty("uuid", bean.uuid)
            addProperty("password", bean.token.orEmpty())
        } else if (!bean.token.isNullOrBlank()) {
            addProperty("token", bean.token)
        }
        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
        if (!sni.isNullOrBlank() && bean.disableSNI != true) addProperty("sni", sni)
        if (bean.disableSNI == true) addProperty("disable-sni", true)
        if (bean.reduceRTT == true) addProperty("reduce-rtt", true)
        if (bean.fastConnect == true) addProperty("fast-open", true)
        if (bean.disablePathMtuDiscovery == true) addProperty("disable-mtu-discovery", true)
        bean.udpRelayMode?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("udp-relay-mode", it) }
        bean.congestionController?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("congestion-controller", it) }
        parseMillis(bean.heartbeat)?.takeIf { it > 0 }?.let { addProperty("heartbeat-interval", it) }
        addAlpn(this, bean.alpn)
        if (bean.allowInsecure == true || DataStore.globalAllowInsecure) {
            addProperty("skip-cert-verify", true)
        }
        bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("fingerprint", it)
        }
    }

    private fun buildAnyTls(bean: AnyTLSBean): JsonObject = JsonObject().apply {
        addProperty("type", "anytls")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("password", bean.password.orEmpty())
        addProperty("udp", true)
        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
        if (!sni.isNullOrBlank() && bean.disableSNI != true) addProperty("sni", sni)
        addAlpn(this, bean.alpn)
        bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("client-fingerprint", it)
        }
        if (bean.allowInsecure == true || DataStore.globalAllowInsecure) {
            addProperty("skip-cert-verify", true)
        }
        bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("fingerprint", it)
        }
        bean.clientMetadata?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("client-metadata", it)
        }
        parseSeconds(bean.idleSessionCheckInterval)?.takeIf { it > 0 }?.let {
            addProperty("idle-session-check-interval", it)
        }
        parseSeconds(bean.idleSessionTimeout)?.takeIf { it > 0 }?.let {
            addProperty("idle-session-timeout", it)
        }
        bean.minIdleSession?.takeIf { it > 0 }?.let {
            addProperty("min-idle-session", it)
        }
        if (!bean.echConfig.isNullOrBlank()) {
            add(
                "ech-opts",
                JsonObject().apply {
                    addProperty("enable", true)
                    addProperty("config", bean.echConfig.trim())
                    bean.echQueryServerName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("query-server-name", it)
                    }
                },
            )
        }
    }

    private fun buildSsh(bean: SSHBean): JsonObject = JsonObject().apply {
        addProperty("type", "ssh")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("username", bean.username.orEmpty())
        if (!bean.password.isNullOrBlank()) {
            addProperty("password", bean.password)
        }
        if (!bean.privateKey.isNullOrBlank()) {
            addProperty("private-key", bean.privateKey)
            bean.privateKeyPassphrase?.takeIf { it.isNotBlank() }?.let {
                addProperty("private-key-passphrase", it)
            }
        }
        bean.publicKey?.split("\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.takeIf { it.isNotEmpty() }?.let { keys ->
            add("host-key", JsonArray().apply { keys.forEach { add(it) } })
        }
    }

    private fun buildSnell(bean: SnellBean): JsonObject = JsonObject().apply {
        addProperty("type", "snell")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("psk", bean.psk.orEmpty())
        addProperty("version", if (bean.version == 6) 6 else 4)
        addProperty("udp", bean.network?.contains("udp", ignoreCase = true) != false)
        bean.userKey?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("userkey", it) }
        bean.mode?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("mode", it) }
        if (bean.reuse != null) addProperty("reuse", bean.reuse)
        bean.obfsMode?.trim()?.takeIf { it.isNotEmpty() }?.let { mode ->
            add(
                "obfs-opts",
                JsonObject().apply {
                    addProperty("mode", mode)
                    bean.obfsHost?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("host", it)
                    }
                },
            )
        }
    }

    private fun buildTrustTunnel(bean: TrustTunnelBean): JsonObject = JsonObject().apply {
        addProperty("type", "trusttunnel")
        addProperty("server", targetAddress(bean))
        addProperty("port", targetPort(bean))
        addProperty("udp", true)
        bean.username?.takeIf { it.isNotBlank() }?.let { addProperty("username", it) }
        bean.password?.takeIf { it.isNotBlank() }?.let { addProperty("password", it) }
        val sni = bean.serverName?.trim()?.takeIf { it.isNotEmpty() }
            ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
        if (!sni.isNullOrBlank()) addProperty("sni", sni)
        addAlpn(this, bean.alpn)
        bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("client-fingerprint", it)
        }
        if (bean.allowInsecure == true || DataStore.globalAllowInsecure) {
            addProperty("skip-cert-verify", true)
        }
        bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }?.let {
            addProperty("fingerprint", it)
        }
        if (bean.healthCheck == true) addProperty("health-check", true)
        if (bean.quic == true) {
            addProperty("quic", true)
            bean.quicCongestionControl?.trim()?.takeIf { it.isNotEmpty() }?.let {
                addProperty("congestion-controller", it)
            }
        }
        if (bean.ech == true && !bean.echConfig.isNullOrBlank()) {
            add(
                "ech-opts",
                JsonObject().apply {
                    addProperty("enable", true)
                    addProperty("config", bean.echConfig.trim())
                    bean.echQueryServerName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("query-server-name", it)
                    }
                },
            )
        }
    }

    private fun populateTransport(proxy: JsonObject, bean: StandardV2RayBean, allowXhttp: Boolean): String? {
        val rawType = bean.type?.lowercase()?.trim().orEmpty().ifEmpty { "tcp" }
        val rawHost = bean.host?.trim().orEmpty()
        val host = rawHost.ifEmpty {
            if (targetAddress(bean) == LOCALHOST) {
                bean.sni?.trim()?.takeIf { it.isNotEmpty() }
                    ?: bean.serverAddress?.trim()?.takeIf { it.isNotEmpty() && !it.isIpAddress() }
                        .orEmpty()
            } else {
                ""
            }
        }
        val path = bean.path?.trim().orEmpty()
        var sniExt: String? = null

        when (rawType) {
            "ws", "httpupgrade" -> {
                proxy.addProperty("network", "ws")
                proxy.add(
                    "ws-opts",
                    JsonObject().apply {
                        addProperty("path", path.ifEmpty { "/" })
                        if (host.isNotEmpty()) {
                            add("headers", JsonObject().apply { addProperty("Host", host) })
                        }
                        if (rawType == "httpupgrade") {
                            addProperty("v2ray-http-upgrade", true)
                        } else {
                            bean.wsMaxEarlyData?.takeIf { it > 0 }?.let {
                                addProperty("max-early-data", it)
                                addProperty(
                                    "early-data-header-name",
                                    bean.earlyDataHeaderName?.takeIf { h -> h.isNotBlank() } ?: "Sec-WebSocket-Protocol",
                                )
                            }
                        }
                    },
                )
                sniExt = host.takeIf { it.isNotEmpty() }
            }

            "grpc" -> {
                proxy.addProperty("network", "grpc")
                proxy.add(
                    "grpc-opts",
                    JsonObject().apply {
                        addProperty("grpc-service-name", path)
                    },
                )
                sniExt = host.takeIf { it.isNotEmpty() }
            }

            "xhttp", "splithttp" -> if (allowXhttp) {
                proxy.addProperty("network", "xhttp")
                proxy.add(
                    "xhttp-opts",
                    JsonObject().apply {
                        addProperty("path", path.ifEmpty { "/" })
                        if (host.isNotEmpty()) addProperty("host", host)
                        bean.xhttpMode?.trim()?.takeIf { it.isNotEmpty() }?.let {
                            addProperty("mode", it)
                        }
                    },
                )
                sniExt = host.takeIf { it.isNotEmpty() }
            }

            "h2" -> {
                proxy.addProperty("network", "h2")
                proxy.add(
                    "h2-opts",
                    JsonObject().apply {
                        addProperty("path", path.ifEmpty { "/" })
                        val hosts = host.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
                        if (hosts.isNotEmpty()) {
                            add("host", JsonArray().apply { hosts.forEach { add(it) } })
                            sniExt = hosts.first()
                        }
                    },
                )
            }

            "http" -> {
                proxy.addProperty("network", "http")
                proxy.add(
                    "http-opts",
                    JsonObject().apply {
                        addProperty("method", "GET")
                        val paths = path.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("/") }
                        add("path", JsonArray().apply { paths.forEach { add(it) } })
                        val hosts = host.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
                        if (hosts.isNotEmpty()) {
                            add(
                                "headers",
                                JsonObject().apply {
                                    add("Host", JsonArray().apply { hosts.forEach { add(it) } })
                                },
                            )
                            sniExt = hosts.first()
                        }
                    },
                )
            }
        }
        return sniExt
    }

    private fun populateTls(
        proxy: JsonObject,
        bean: StandardV2RayBean,
        sniExt: String?,
        sniKey: String,
        forceTls: Boolean = false,
    ) {
        val isReality = bean.security == "reality" || !bean.realityPubKey.isNullOrBlank()
        val isTls = forceTls || isReality || bean.security == "tls"
        if (!isTls) return

        if (!forceTls) {
            proxy.addProperty("tls", true)
        }
        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: sniExt?.takeIf { it.isNotBlank() && !it.isIpAddress() }
            ?: bean.serverAddress?.takeIf { it.isNotBlank() && !it.isIpAddress() }
        if (!sni.isNullOrBlank() && bean.disableSNI != true) {
            proxy.addProperty(sniKey, sni)
        }
        addAlpn(proxy, bean.alpn)
        bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }?.let {
            proxy.addProperty("client-fingerprint", it)
        } ?: if (isReality) {
            proxy.addProperty("client-fingerprint", "chrome")
        } else {
            Unit
        }
        if (isReality) {
            proxy.add(
                "reality-opts",
                JsonObject().apply {
                    addProperty("public-key", bean.realityPubKey.orEmpty().trim())
                    bean.realityShortId?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("short-id", it)
                    }
                },
            )
        } else {
            if (bean.allowInsecure == true || DataStore.globalAllowInsecure) {
                proxy.addProperty("skip-cert-verify", true)
            }
            bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }?.let {
                proxy.addProperty("fingerprint", it)
            }
            bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                proxy.addProperty("name-cert-verify", it)
            }
            if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
                proxy.add(
                    "ech-opts",
                    JsonObject().apply {
                        addProperty("enable", true)
                        addProperty("config", bean.echConfig.trim())
                    },
                )
            }
        }
    }

    private fun applySingMux(proxy: JsonObject, bean: AbstractBean) {
        if (!DataStore.mihomoMuxEnabled) return
        val type = proxy.get("type")?.asString.orEmpty()
        if (type !in setOf("vless", "vmess", "trojan", "ss")) return
        if (type == "vless" && bean is VMessBean && !bean.encryption.isNullOrBlank() && bean.encryption != "none") return
        proxy.add(
            "smux",
            JsonObject().apply {
                addProperty("enabled", true)
                addProperty("protocol", DataStore.mihomoMuxProtocol.ifBlank { "h2mux" })
                addProperty("max-connections", (DataStore.mihomoMuxMaxConnections.trim().toIntOrNull() ?: 4).coerceIn(1, 32))
                if (DataStore.mihomoMuxPadding) addProperty("padding", true)
            },
        )
    }

    private fun addAlpn(target: JsonObject, rawAlpn: String?) {
        val alpnList = rawAlpn
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }
            ?: return
        target.add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
    }

    private fun parseWireGuardReservedBytes(raw: String?): List<Int>? {
        val trimmed = raw?.trim()?.removePrefix("[")?.removeSuffix("]")?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val asInts = trimmed.split(",").mapNotNull { it.trim().toIntOrNull() }
        if (asInts.size == 3 && asInts.all { it in 0..255 }) {
            return asInts
        }
        return runCatching {
            val decoded = Base64.decode(trimmed, Base64.DEFAULT)
            if (decoded.size == 3) decoded.map { it.toInt() and 0xFF } else null
        }.getOrNull()
    }

    private fun parseSeconds(raw: String?): Int? {
        val s = raw?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
        s.toIntOrNull()?.let { return it }
        return when {
            s.endsWith("ms") -> s.removeSuffix("ms").trim().toIntOrNull()?.div(1000)
            s.endsWith("s") -> s.removeSuffix("s").trim().toIntOrNull()
            s.endsWith("m") -> s.removeSuffix("m").trim().toIntOrNull()?.times(60)
            s.endsWith("h") -> s.removeSuffix("h").trim().toIntOrNull()?.times(3600)
            else -> null
        }
    }

    private fun parseMillis(raw: String?): Int? {
        val s = raw?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
        s.toIntOrNull()?.let { return it }
        return when {
            s.endsWith("ms") -> s.removeSuffix("ms").trim().toIntOrNull()
            s.endsWith("s") -> s.removeSuffix("s").trim().toIntOrNull()?.times(1000)
            s.endsWith("m") -> s.removeSuffix("m").trim().toIntOrNull()?.times(60_000)
            else -> null
        }
    }

    private fun parseJsonElementSafe(raw: String): JsonElement? = runCatching {
        JsonParser.parseString(raw)
    }.getOrNull()

    private fun parseJsonObjectSafe(raw: String): JsonObject? = parseJsonElementSafe(raw)?.takeIf { it.isJsonObject }?.asJsonObject
}
