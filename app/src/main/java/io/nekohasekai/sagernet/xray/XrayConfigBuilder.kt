package io.nekohasekai.sagernet.xray

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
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
import io.nekohasekai.sagernet.fmt.socks.SOCKSBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.ktx.isIpAddress
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import java.io.StringReader
import java.net.IDN
import moe.matsuri.nb4a.plugin.Plugins
import moe.matsuri.nb4a.proxy.config.ConfigBean

/**
 * Xray-core JSON configuration builder mirroring v2rayNG (CoreOutboundBuilder + CoreConfigManager)
 * so all supported MeowBox protocols can run via the bundled/external Xray-core plugin (`libxray.so`).
 */
object XrayConfigBuilder {

    const val PLUGIN_ID = "xray-plugin"

    private val prettyGson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    fun isXrayPluginInstalled(): Boolean = runCatching {
        Plugins.getPluginExternal(PLUGIN_ID) != null
    }.getOrDefault(false)

    fun isAnyProtocolUsingXray(): Boolean = DataStore.providerVless == 1 ||
        DataStore.providerVmess == 1 ||
        DataStore.providerTrojan == 1 ||
        DataStore.providerShadowsocks == 1 ||
        DataStore.providerSocks == 1 ||
        DataStore.providerHttp == 1 ||
        DataStore.providerWireguard == 1 ||
        DataStore.providerHysteria2 == 2 ||
        DataStore.providerMasque == 1

    fun isBeanProtocolUsingXray(bean: AbstractBean): Boolean = when (bean) {
        is VMessBean -> if (bean.isVLESS) DataStore.providerVless == 1 else DataStore.providerVmess == 1
        is TrojanBean -> DataStore.providerTrojan == 1
        is ShadowsocksBean -> DataStore.providerShadowsocks == 1
        is SOCKSBean -> DataStore.providerSocks == 1
        is HttpBean -> DataStore.providerHttp == 1
        is WireGuardBean -> DataStore.providerWireguard == 1
        is HysteriaBean -> bean.protocolVersion == 2 && DataStore.providerHysteria2 == 2
        is MASQUEBean -> DataStore.providerMasque == 1
        else -> false
    }

    /**
     * Protocols natively supported by Xray-core (matching v2rayNG's CoreOutboundBuilder).
     */
    fun isProtocolSupported(entity: ProxyEntity): Boolean = when (entity.type) {
        ProxyEntity.TYPE_VMESS,
        ProxyEntity.TYPE_TROJAN,
        ProxyEntity.TYPE_SS,
        ProxyEntity.TYPE_SOCKS,
        ProxyEntity.TYPE_HTTP,
        ProxyEntity.TYPE_WG,
        ProxyEntity.TYPE_MASQUE,
        ProxyEntity.TYPE_DIRECT,
        -> true

        ProxyEntity.TYPE_HYSTERIA -> entity.hysteriaBean?.protocolVersion == 2

        ProxyEntity.TYPE_CONFIG -> entity.configBean?.core == 1

        else -> false
    }

    /**
     * Determines whether a ProxyEntity should be routed through the Xray plugin.
     */
    fun shouldUseXrayPlugin(entity: ProxyEntity): Boolean {
        if (!isProtocolSupported(entity)) return false
        return when (entity.type) {
            ProxyEntity.TYPE_VMESS -> if (entity.vmessBean?.isVLESS == true) {
                DataStore.providerVless == 1
            } else {
                DataStore.providerVmess == 1
            }

            ProxyEntity.TYPE_TROJAN -> DataStore.providerTrojan == 1

            ProxyEntity.TYPE_SS -> DataStore.providerShadowsocks == 1

            ProxyEntity.TYPE_SOCKS -> DataStore.providerSocks == 1

            ProxyEntity.TYPE_HTTP -> DataStore.providerHttp == 1

            ProxyEntity.TYPE_WG -> DataStore.providerWireguard == 1

            ProxyEntity.TYPE_HYSTERIA -> entity.hysteriaBean?.protocolVersion == 2 && DataStore.providerHysteria2 == 2

            ProxyEntity.TYPE_MASQUE -> DataStore.providerMasque == 1

            ProxyEntity.TYPE_CONFIG -> entity.configBean?.core == 1

            else -> false
        }
    }

    /**
     * Builds a complete Xray-core JSON configuration with a local SOCKS5 inbound on [localPort]
     * bridged from sing-box and an outbound built from [bean].
     */
    fun buildConfig(bean: AbstractBean, localPort: Int): String {
        if (bean is ConfigBean) {
            return buildCustomConfig(bean, localPort)
        }
        val root = JsonObject()

        // 1. Log (matching v2rayNG PREF_LOGLEVEL)
        root.add(
            "log",
            JsonObject().apply {
                addProperty("loglevel", DataStore.xrayLogLevel.ifBlank { "warning" })
            },
        )

        // 1b. Policy (matching v2rayNG v2ray_config.json)
        root.add(
            "policy",
            JsonObject().apply {
                add(
                    "levels",
                    JsonObject().apply {
                        add(
                            "8",
                            JsonObject().apply {
                                addProperty("handshake", 4)
                                addProperty("connIdle", 300)
                                addProperty("uplinkOnly", 1)
                                addProperty("downlinkOnly", 1)
                            },
                        )
                    },
                )
            },
        )

        // 2. Local SOCKS5 inbound bridged from sing-box
        val inbounds = JsonArray()
        val socksInbound = JsonObject().apply {
            addProperty("tag", "socks-in")
            addProperty("listen", LOCALHOST)
            addProperty("port", localPort)
            addProperty("protocol", "socks")
            add(
                "settings",
                JsonObject().apply {
                    addProperty("auth", "noauth")
                    addProperty("udp", DataStore.xraySocksUdp)
                    addProperty("userLevel", 8)
                },
            )
            add(
                "sniffing",
                JsonObject().apply {
                    addProperty("enabled", DataStore.xraySniffingEnabled)
                    add(
                        "destOverride",
                        JsonArray().apply {
                            add("http")
                            add("tls")
                            add("quic")
                        },
                    )
                    addProperty("routeOnly", DataStore.xrayRouteOnlyEnabled)
                },
            )
        }
        inbounds.add(socksInbound)
        root.add("inbounds", inbounds)

        // 3. Outbounds
        val outbounds = JsonArray()
        val proxyOutbound = buildOutbound(bean)
        outbounds.add(proxyOutbound)
        outbounds.add(
            JsonObject().apply {
                addProperty("tag", "direct")
                addProperty("protocol", "freedom")
            },
        )
        root.add("outbounds", outbounds)

        // 4. Fallback DNS (Android has no /etc/resolv.conf for standalone Go binaries)
        root.add(
            "dns",
            JsonObject().apply {
                add(
                    "servers",
                    JsonArray().apply {
                        add("1.1.1.1")
                        add("8.8.8.8")
                    },
                )
            },
        )

        // 5. Routing (default AsIs when bridged behind sing-box; configurable in Xray-core Settings)
        root.add(
            "routing",
            JsonObject().apply {
                addProperty("domainStrategy", DataStore.xrayRoutingDomainStrategy.ifBlank { "AsIs" })
            },
        )

        return prettyGson.toJson(root)
    }

    /**
     * Exports a standalone v2rayNG-compatible Xray-core JSON configuration using the real
     * serverAddress/serverPort (no sing-box localhost mapping).
     */
    private fun buildCustomConfig(bean: ConfigBean, localPort: Int): String {
        val raw = bean.config.orEmpty().trim()
        val parsed = runCatching {
            JsonParser.parseReader(JsonReader(StringReader(raw)).apply { isLenient = true })
        }.getOrNull()?.takeIf { it.isJsonObject }?.asJsonObject
            ?: throw IllegalArgumentException("Invalid Xray-core JSON configuration")

        val socksInbound = JsonObject().apply {
            addProperty("tag", "meowbox-socks-in")
            addProperty("listen", LOCALHOST)
            addProperty("port", localPort)
            addProperty("protocol", "socks")
            add(
                "settings",
                JsonObject().apply {
                    addProperty("auth", "noauth")
                    addProperty("udp", DataStore.xraySocksUdp)
                },
            )
            add(
                "sniffing",
                JsonObject().apply {
                    addProperty("enabled", DataStore.xraySniffingEnabled)
                    add(
                        "destOverride",
                        JsonArray().apply {
                            add("http")
                            add("tls")
                            add("quic")
                        },
                    )
                    addProperty("routeOnly", DataStore.xrayRouteOnlyEnabled)
                },
            )
        }

        if (bean.type == 1) {
            if (!parsed.has("tag")) parsed.addProperty("tag", "proxy")
            val root = JsonObject().apply {
                add("log", JsonObject().apply { addProperty("loglevel", DataStore.xrayLogLevel.ifBlank { "warning" }) })
                add("inbounds", JsonArray().apply { add(socksInbound) })
                add(
                    "outbounds",
                    JsonArray().apply {
                        add(parsed)
                        add(
                            JsonObject().apply {
                                addProperty("tag", "direct")
                                addProperty("protocol", "freedom")
                            },
                        )
                    },
                )
                add(
                    "dns",
                    JsonObject().apply {
                        add(
                            "servers",
                            JsonArray().apply {
                                add("1.1.1.1")
                                add("8.8.8.8")
                            },
                        )
                    },
                )
                add("routing", JsonObject().apply { addProperty("domainStrategy", DataStore.xrayRoutingDomainStrategy.ifBlank { "AsIs" }) })
            }
            return prettyGson.toJson(root)
        }

        val newInbounds = JsonArray().apply { add(socksInbound) }
        parsed.get("inbounds")?.takeIf { it.isJsonArray }?.asJsonArray?.forEach { elem ->
            val obj = elem.takeIf { it.isJsonObject }?.asJsonObject ?: return@forEach
            val proto = obj.get("protocol")?.asString?.lowercase().orEmpty()
            val port = obj.get("port")?.takeIf { it.isJsonPrimitive }?.asString?.toIntOrNull()
            if (proto == "tun" || port == localPort) return@forEach
            newInbounds.add(obj)
        }
        parsed.add("inbounds", newInbounds)
        return prettyGson.toJson(parsed)
    }

    fun exportV2rayNGConfig(entity: ProxyEntity): String {
        entity.configBean?.let { return it.config.orEmpty() }
        val bean = entity.requireBean().clone()
        bean.finalAddress = bean.serverAddress
        bean.finalPort = bean.serverPort ?: 443

        val root = JsonObject()
        root.addProperty("remarks", entity.displayName())
        root.add(
            "log",
            JsonObject().apply {
                addProperty("loglevel", DataStore.xrayLogLevel.ifBlank { "warning" })
            },
        )
        root.add("stats", JsonObject())
        root.add(
            "policy",
            JsonObject().apply {
                add(
                    "levels",
                    JsonObject().apply {
                        add(
                            "8",
                            JsonObject().apply {
                                addProperty("handshake", 4)
                                addProperty("connIdle", 300)
                                addProperty("uplinkOnly", 1)
                                addProperty("downlinkOnly", 1)
                            },
                        )
                    },
                )
                add(
                    "system",
                    JsonObject().apply {
                        addProperty("statsOutboundUplink", true)
                        addProperty("statsOutboundDownlink", true)
                    },
                )
            },
        )
        root.add(
            "inbounds",
            JsonArray().apply {
                add(
                    JsonObject().apply {
                        addProperty("tag", "socks")
                        addProperty("listen", LOCALHOST)
                        addProperty("port", 10808)
                        addProperty("protocol", "socks")
                        add(
                            "settings",
                            JsonObject().apply {
                                addProperty("auth", "noauth")
                                addProperty("udp", true)
                                addProperty("userLevel", 8)
                            },
                        )
                        add(
                            "sniffing",
                            JsonObject().apply {
                                addProperty("enabled", DataStore.xraySniffingEnabled)
                                add(
                                    "destOverride",
                                    JsonArray().apply {
                                        add("http")
                                        add("tls")
                                        add("quic")
                                    },
                                )
                                addProperty("routeOnly", DataStore.xrayRouteOnlyEnabled)
                            },
                        )
                    },
                )
            },
        )
        root.add(
            "outbounds",
            JsonArray().apply {
                add(buildOutbound(bean))
                add(
                    JsonObject().apply {
                        addProperty("tag", "direct")
                        addProperty("protocol", "freedom")
                    },
                )
                add(
                    JsonObject().apply {
                        addProperty("tag", "block")
                        addProperty("protocol", "freedom")
                        add(
                            "settings",
                            JsonObject().apply {
                                add(
                                    "firewall",
                                    JsonArray().apply {
                                        add(
                                            JsonObject().apply {
                                                addProperty("action", "block")
                                            },
                                        )
                                    },
                                )
                            },
                        )
                    },
                )
            },
        )
        root.add(
            "routing",
            JsonObject().apply {
                addProperty("domainStrategy", DataStore.xrayRoutingDomainStrategy.ifBlank { "AsIs" })
                add("rules", JsonArray())
            },
        )
        return prettyGson.toJson(root)
    }

    private fun toIdnHost(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.isIpAddress()) return trimmed
        return runCatching { IDN.toASCII(trimmed) }.getOrDefault(trimmed)
    }

    private fun targetAddress(bean: AbstractBean): String = toIdnHost(bean.finalAddress?.takeIf { it.isNotBlank() } ?: bean.serverAddress.orEmpty())

    private fun targetPort(bean: AbstractBean): Int = if (bean.finalPort > 0) bean.finalPort else (bean.serverPort ?: 443)

    private fun buildOutbound(bean: AbstractBean): JsonObject {
        val outbound = when (bean) {
            is VMessBean -> if (bean.isVLESS) buildVlessOutbound(bean) else buildVmessOutbound(bean)

            is TrojanBean -> buildTrojanOutbound(bean)

            is ShadowsocksBean -> buildShadowsocksOutbound(bean)

            is SOCKSBean -> buildSocksOutbound(bean)

            is HttpBean -> buildHttpOutbound(bean)

            is WireGuardBean -> buildWireGuardOutbound(bean)

            is HysteriaBean -> buildHysteria2Outbound(bean)

            is MASQUEBean -> buildMasqueOutbound(bean)

            is DirectBean -> JsonObject().apply {
                addProperty("protocol", "freedom")
            }

            else -> throw IllegalArgumentException("Unsupported Xray protocol: ${bean.javaClass.simpleName}")
        }
        outbound.addProperty("tag", "proxy")
        applyGlobalMuxSettings(outbound, bean)
        applySockoptSettings(outbound, bean)
        return outbound
    }

    private fun buildVmessOutbound(bean: VMessBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "vmess")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("id", bean.uuid.orEmpty())
            addProperty("security", bean.encryption?.takeIf { it.isNotBlank() } ?: "auto")
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val sniExt = populateStandardTransport(stream, bean)
        populateStandardTls(stream, bean, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildVlessOutbound(bean: VMessBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "vless")
        val vlessEnc = bean.vlessEncryption?.trim()?.takeIf { it.isNotEmpty() } ?: "none"
        val flow = if (bean.type.equals("xdrive", ignoreCase = true)) null else bean.encryption?.trim()?.takeIf { it.isNotEmpty() && it != "none" }
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("id", bean.uuid.orEmpty())
            addProperty("encryption", vlessEnc)
            if (!flow.isNullOrEmpty()) {
                addProperty("flow", flow)
            }
            bean.vlessSeed?.trim()?.takeIf { it.isNotEmpty() }?.let {
                addProperty("seed", it)
            }
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val sniExt = populateStandardTransport(stream, bean)
        populateStandardTls(stream, bean, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildTrojanOutbound(bean: TrojanBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "trojan")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("password", bean.password.orEmpty())
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val sniExt = populateStandardTransport(stream, bean)
        populateStandardTls(stream, bean, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildShadowsocksOutbound(bean: ShadowsocksBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "shadowsocks")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("password", bean.password.orEmpty())
            addProperty("method", bean.method?.takeIf { it.isNotBlank() } ?: "aes-256-gcm")
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val adapter = VMessBean().apply {
            serverAddress = bean.serverAddress
            serverPort = bean.serverPort
            type = bean.type?.takeIf { it.isNotBlank() } ?: "tcp"
            headerType = bean.headerType.orEmpty()
            host = bean.host.orEmpty()
            path = bean.path.orEmpty()
            xhttpMode = bean.xhttpMode.orEmpty()
            xhttpExtra = bean.xhttpExtra.orEmpty()
            kcpMtu = bean.kcpMtu ?: 0
            kcpTti = bean.kcpTti ?: 0
            grpcMode = bean.grpcMode.orEmpty()
            xdriveService = bean.xdriveService.orEmpty()
            xdriveSecrets = bean.xdriveSecrets.orEmpty()
            xdriveExtra = bean.xdriveExtra.orEmpty()
            finalMask = bean.finalMask.orEmpty()
            security = bean.security?.takeIf { it.isNotBlank() } ?: "none"
            sni = bean.sni.orEmpty()
            alpn = bean.alpn.orEmpty()
            utlsFingerprint = bean.utlsFingerprint.orEmpty()
            allowInsecure = bean.allowInsecure == true
            enableECH = !bean.echConfig.isNullOrBlank()
            echConfig = bean.echConfig.orEmpty()
            verifyPeerCertByName = bean.verifyPeerCertByName.orEmpty()
            certificateSha256 = bean.certificateSha256.orEmpty()
            realityPubKey = bean.realityPubKey.orEmpty()
            realityShortId = bean.realityShortId.orEmpty()
            realitySpiderX = bean.realitySpiderX.orEmpty()
            mldsa65Verify = bean.mldsa65Verify.orEmpty()
            tlsFragment = bean.tlsFragment == true
            xrayFragmentPackets = bean.xrayFragmentPackets.orEmpty()
            xrayFragmentLength = bean.xrayFragmentLength.orEmpty()
            xrayFragmentInterval = bean.xrayFragmentInterval.orEmpty()
            xrayFragmentMaxSplit = bean.xrayFragmentMaxSplit.orEmpty()
        }
        val sniExt = populateStandardTransport(stream, adapter)
        populateStandardTls(stream, adapter, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildSocksOutbound(bean: SOCKSBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "socks")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("level", 8)
            if (!bean.username.isNullOrBlank()) {
                addProperty("user", bean.username)
                addProperty("pass", bean.password.orEmpty())
            }
        }
        out.add("settings", settings)
        return out
    }

    private fun buildHttpOutbound(bean: HttpBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "http")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("level", 8)
            if (!bean.username.isNullOrBlank()) {
                addProperty("user", bean.username)
                addProperty("pass", bean.password.orEmpty())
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
        }
        out.add("settings", settings)
        if (bean.security == "tls") {
            val stream = JsonObject().apply {
                addProperty("network", "tcp")
            }
            populateStandardTls(stream, bean, null)
            out.add("streamSettings", stream)
        }
        return out
    }

    private fun buildWireGuardOutbound(bean: WireGuardBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "wireguard")

        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val rawAddresses = bean.localAddress
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.ifEmpty { null }
            ?: listOf("172.16.0.2/32", "2606:4700:110:8f81:d551:a0:532e:a2b3/128")
        val addresses = if (ipv6Enabled) {
            rawAddresses
        } else {
            rawAddresses.filter { !it.contains(":") }.ifEmpty { listOf("172.16.0.2/32") }
        }

        val endpointHost = targetAddress(bean).wrapIPV6Host()
        val peer = JsonObject().apply {
            addProperty("publicKey", bean.peerPublicKey.orEmpty())
            bean.peerPreSharedKey?.takeIf { it.isNotBlank() }?.let {
                addProperty("preSharedKey", it)
            }
            addProperty("endpoint", "$endpointHost:${targetPort(bean)}")
            bean.persistentKeepaliveInterval?.takeIf { it > 0 }?.let {
                addProperty("keepAlive", it)
            }
            bean.allowedIPs?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.takeIf { it.isNotEmpty() }?.let { ips ->
                add("allowedIPs", JsonArray().apply { ips.forEach { add(it) } })
            }
        }

        val settings = JsonObject().apply {
            addProperty("secretKey", bean.privateKey.orEmpty())
            add("address", JsonArray().apply { addresses.forEach { add(it) } })
            add("peers", JsonArray().apply { add(peer) })
            addProperty("mtu", bean.mtu?.takeIf { it > 0 } ?: 1420)
            val reserved = parseWireGuardReservedBytes(bean.reserved)
            if (reserved != null) {
                add("reserved", JsonArray().apply { reserved.forEach { add(it) } })
            }
            val defaultDns = listOf("1.1.1.1", "1.0.0.1", "2606:4700:4700::1111", "2606:4700:4700::1001")
            val rawDns = bean.remoteDNS?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.ifEmpty { null } ?: defaultDns
            val remoteDns = if (ipv6Enabled) rawDns else rawDns.filter { !it.contains(":") }.ifEmpty { listOf("1.1.1.1", "1.0.0.1") }
            add("remoteDNS", JsonArray().apply { remoteDns.forEach { add(it) } })
            if (bean.noKernelTun == true) {
                addProperty("noKernelTun", true)
            }
        }
        out.add("settings", settings)
        bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawMask ->
            parseJsonElementSafe(rawMask)?.let { parsed ->
                out.add("streamSettings", JsonObject().apply { add("finalmask", parsed) })
            }
        }
        return out
    }

    private fun buildHysteria2Outbound(bean: HysteriaBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "hysteria")
        val settings = JsonObject().apply {
            addProperty("version", 2)
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
        }
        out.add("settings", settings)

        val stream = JsonObject().apply {
            addProperty("network", "hysteria")
            add(
                "hysteriaSettings",
                JsonObject().apply {
                    addProperty("version", 2)
                    addProperty("auth", bean.authPayload.orEmpty())
                    parseSeconds(bean.idleTimeout)?.takeIf { it > 0 }?.let {
                        addProperty("udpIdleTimeout", it.coerceIn(2, 600))
                    }
                },
            )
            addProperty("security", "tls")
            val sni = bean.sni?.takeIf { it.isNotBlank() }
                ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
            val alpnList = bean.alpn
                ?.split("\n", ",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.ifEmpty { null }
                ?: listOf("h3")
            val pinnedSha = bean.certificateSha256?.takeIf { it.isNotBlank() }
            val wantRelaxedVerify = (bean.allowInsecure == true || DataStore.globalAllowInsecure) && pinnedSha.isNullOrBlank()
            add(
                "tlsSettings",
                JsonObject().apply {
                    if (!sni.isNullOrBlank()) addProperty("serverName", sni)
                    add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
                    if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
                        addProperty("echConfigList", bean.echConfig)
                    }
                    val vcn = bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }
                        ?: if (wantRelaxedVerify) buildRelaxedVerifyNames(sni, null, bean.serverAddress) else null
                    if (!vcn.isNullOrBlank()) {
                        addProperty("verifyPeerCertByName", vcn)
                    }
                    if (!pinnedSha.isNullOrBlank()) {
                        addProperty("pinnedPeerCertSha256", pinnedSha)
                    }
                },
            )

            // FinalMask: quicParams + salamander obfs + udphop port hopping (matching v2rayNG)
            val udpMasks = JsonArray()
            if (!bean.obfuscation.isNullOrBlank() && !bean.obfsType.equals("none", ignoreCase = true)) {
                udpMasks.add(
                    JsonObject().apply {
                        addProperty("type", "salamander")
                        add(
                            "settings",
                            JsonObject().apply {
                                addProperty("password", bean.obfuscation)
                                if (bean.obfsType.equals("gecko", ignoreCase = true) ||
                                    (bean.obfsMinPacketSize ?: 0) > 0 || (bean.obfsMaxPacketSize ?: 0) > 0
                                ) {
                                    val minP = (bean.obfsMinPacketSize?.takeIf { it > 0 } ?: 512).coerceIn(1, 2048)
                                    val maxP = (bean.obfsMaxPacketSize?.takeIf { it > 0 } ?: 1200).coerceIn(minP, 2048)
                                    addProperty("packetSize", "$minP-$maxP")
                                }
                            },
                        )
                    },
                )
            }
            val portHopping = if (targetAddress(bean) == LOCALHOST) {
                null
            } else {
                bean.serverPorts?.trim()?.takeIf { it.contains("-") || it.contains(",") }
            }
            if (!portHopping.isNullOrBlank()) {
                val rawInterval = bean.hopInterval?.takeIf { it >= 5 }?.toString() ?: normalizePortHoppingInterval(DataStore.xrayHysteriaPortHoppingInterval)
                udpMasks.add(
                    JsonObject().apply {
                        addProperty("type", "udphop")
                        add(
                            "settings",
                            JsonObject().apply {
                                addProperty("mode", "intervallocal,intervalremote")
                                addProperty("interval", rawInterval)
                                addProperty("remotePorts", portHopping)
                            },
                        )
                    },
                )
            }

            val upMbps = bean.uploadMbps?.takeIf { it > 0 } ?: DataStore.uploadSpeed.takeIf { it > 0 }
            val downMbps = bean.downloadMbps?.takeIf { it > 0 } ?: DataStore.downloadSpeed.takeIf { it > 0 }
            val quicParams = JsonObject().apply {
                if (upMbps != null) addProperty("brutalUp", "${upMbps}mbps")
                if (downMbps != null) addProperty("brutalDown", "${downMbps}mbps")
                if (upMbps != null || downMbps != null) {
                    addProperty("congestion", "brutal")
                } else {
                    bean.bbrProfile?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("congestion", "bbr")
                        addProperty("bbrProfile", it)
                    }
                }
                parseSeconds(bean.keepAlivePeriod)?.takeIf { it > 0 }?.let { addProperty("keepAlivePeriod", it) }
                if (bean.disableMtuDiscovery == true) addProperty("disablePathMTUDiscovery", true)
                bean.streamReceiveWindow?.takeIf { it > 0 }?.let { addProperty("initStreamReceiveWindow", it) }
                bean.connectionReceiveWindow?.takeIf { it > 0 }?.let { addProperty("initConnReceiveWindow", it) }
            }

            val finalMask = JsonObject().apply {
                if (udpMasks.size() > 0) add("udp", udpMasks)
                if (quicParams.size() > 0) add("quicParams", quicParams)
            }
            if (finalMask.size() > 0) {
                add("finalmask", finalMask)
            }
            bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawMask ->
                parseJsonElementSafe(rawMask)?.let { add("finalmask", it) }
            }
        }
        out.add("streamSettings", stream)
        return out
    }

    private fun buildMasqueOutbound(bean: MASQUEBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "masque")
        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val defaultDns = listOf("1.1.1.1", "1.0.0.1", "2606:4700:4700::1111", "2606:4700:4700::1001")
        val rawDns = bean.remoteDNS?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.ifEmpty { null } ?: defaultDns
        val remoteDns = if (ipv6Enabled) rawDns else rawDns.filter { !it.contains(":") }.ifEmpty { listOf("1.1.1.1", "1.0.0.1") }

        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            add("remoteDNS", JsonArray().apply { remoteDns.forEach { add(it) } })
        }
        out.add("settings", settings)

        val stream = JsonObject().apply {
            addProperty("network", "masque")
            val isWarp = !bean.warpPrivateKey.isNullOrBlank() || !bean.warpPublicKey.isNullOrBlank()
            val reqHost = bean.requestHost?.trim()?.takeIf { it.isNotEmpty() }
                ?: if (!isWarp) bean.sni?.trim()?.takeIf { it.isNotEmpty() } else null
            val masqueSettings = JsonObject().apply {
                if (!reqHost.isNullOrBlank()) addProperty("host", reqHost)
                bean.path?.takeIf { it.isNotBlank() }?.let { addProperty("path", it) }
                if (!isWarp) {
                    bean.username?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("user", it) }
                    bean.password?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("pass", it) }
                }
                if (!bean.headers.isNullOrBlank()) {
                    parseJsonObjectSafe(bean.headers)?.let { add("headers", it) }
                }
                if (isWarp) {
                    val rawAddrs = bean.localAddress?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.ifEmpty { null }
                        ?: listOf("172.16.0.2/32", "2606:4700:110:8a36::2/128")
                    val addrs = if (ipv6Enabled) rawAddrs else rawAddrs.filter { !it.contains(":") }.ifEmpty { listOf("172.16.0.2/32") }
                    add(
                        "warp",
                        JsonObject().apply {
                            addProperty("privateKey", bean.warpPrivateKey.orEmpty())
                            addProperty("publicKey", bean.warpPublicKey.orEmpty())
                            add("address", JsonArray().apply { addrs.forEach { add(it) } })
                        },
                    )
                }
            }
            add("masqueSettings", masqueSettings)
            addProperty("security", "tls")
            val sni = bean.sni?.takeIf { it.isNotBlank() }
                ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
            val alpnList = bean.alpn
                ?.split("\n", ",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.ifEmpty { null }
                ?: if (bean.httpVersion == 2) listOf("h2") else listOf("h3")
            add(
                "tlsSettings",
                JsonObject().apply {
                    val pinnedSha = bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }
                    val wantRelaxedVerify = (bean.allowInsecure == true || DataStore.globalAllowInsecure) && pinnedSha.isNullOrEmpty()
                    if (!sni.isNullOrBlank()) addProperty("serverName", sni)
                    add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
                    bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("fingerprint", it)
                    }
                    if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
                        addProperty("echConfigList", bean.echConfig.trim())
                    }
                    val vcn = bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }
                        ?: if (wantRelaxedVerify) buildRelaxedVerifyNames(sni, bean.requestHost, bean.serverAddress) else null
                    if (!vcn.isNullOrBlank()) {
                        addProperty("verifyPeerCertByName", vcn)
                    }
                    if (!pinnedSha.isNullOrBlank()) {
                        addProperty("pinnedPeerCertSha256", pinnedSha)
                    }
                },
            )
            bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawMask ->
                parseJsonElementSafe(rawMask)?.let { add("finalmask", it) }
            }
        }
        out.add("streamSettings", stream)
        return out
    }

    private fun populateStandardTransport(stream: JsonObject, bean: StandardV2RayBean): String? {
        val rawType = bean.type?.lowercase()?.trim().orEmpty().ifEmpty { "tcp" }
        val network = when (rawType) {
            "splithttp" -> "xhttp"
            else -> rawType
        }
        stream.addProperty("network", network)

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

        when (network) {
            "tcp" -> {
                val headerType = bean.headerType?.trim()?.lowercase().orEmpty()
                val headerObj = JsonObject().apply {
                    if (headerType == "http") {
                        addProperty("type", "http")
                        val hosts = host.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
                        val paths = path.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("/") }
                        add(
                            "request",
                            JsonObject().apply {
                                addProperty("version", "1.1")
                                addProperty("method", "GET")
                                add("path", JsonArray().apply { paths.forEach { add(it) } })
                                add(
                                    "headers",
                                    JsonObject().apply {
                                        if (hosts.isNotEmpty()) {
                                            add("Host", JsonArray().apply { hosts.forEach { add(it) } })
                                        }
                                        add(
                                            "User-Agent",
                                            JsonArray().apply {
                                                add("Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.6478.122 Mobile Safari/537.36")
                                            },
                                        )
                                        add("Accept-Encoding", JsonArray().apply { add("gzip, deflate") })
                                        add("Connection", JsonArray().apply { add("keep-alive") })
                                        addProperty("Pragma", "no-cache")
                                    },
                                )
                            },
                        )
                        sniExt = hosts.firstOrNull()
                    } else {
                        addProperty("type", "none")
                        sniExt = host.takeIf { it.isNotEmpty() }
                    }
                }
                stream.add("tcpSettings", JsonObject().apply { add("header", headerObj) })
            }

            "ws" -> {
                var wsPath = path.ifEmpty { "/" }
                val ed = bean.wsMaxEarlyData ?: 0
                if (ed > 0 && !wsPath.contains("ed=")) {
                    wsPath += if (wsPath.contains("?")) "&ed=$ed" else "?ed=$ed"
                }
                val wsSettings = JsonObject().apply {
                    if (host.isNotEmpty()) addProperty("host", host)
                    addProperty("path", wsPath)
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("wsSettings", wsSettings)
            }

            "httpupgrade" -> {
                val huSettings = JsonObject().apply {
                    if (host.isNotEmpty()) addProperty("host", host)
                    addProperty("path", path.ifEmpty { "/" })
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("httpupgradeSettings", huSettings)
            }

            "xhttp" -> {
                val xhttpSettings = JsonObject().apply {
                    if (host.isNotEmpty()) addProperty("host", host)
                    addProperty("path", path.ifEmpty { "/" })
                    val mode = bean.xhttpMode?.trim()?.takeIf { it.isNotEmpty() }
                    if (mode != null) addProperty("mode", mode)
                    bean.xhttpExtra?.trim()?.takeIf { it.isNotEmpty() }?.let { extra ->
                        parseJsonElementSafe(extra)?.let { add("extra", it) }
                    }
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("xhttpSettings", xhttpSettings)
            }

            "grpc" -> {
                val grpcSettings = JsonObject().apply {
                    addProperty("serviceName", path)
                    if (host.isNotEmpty()) addProperty("authority", host)
                    addProperty("multiMode", bean.grpcMode.equals("multi", ignoreCase = true))
                    addProperty("idle_timeout", 60)
                    addProperty("health_check_timeout", 20)
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("grpcSettings", grpcSettings)
            }

            "kcp" -> {
                val kcpSettings = JsonObject().apply {
                    bean.kcpMtu?.takeIf { it > 0 }?.let { addProperty("mtu", it) }
                    bean.kcpTti?.takeIf { it > 0 }?.let { addProperty("tti", it) }
                }
                stream.add("kcpSettings", kcpSettings)
                val udpMasks = JsonArray().apply {
                    add(
                        JsonObject().apply {
                            addProperty("type", "mkcp-legacy")
                            if (path.isNotEmpty()) {
                                add("settings", JsonObject().apply { addProperty("value", path) })
                            }
                        },
                    )
                    val kcpHeader = bean.headerType?.trim()?.takeIf { it.isNotEmpty() && it != "none" }
                    if (kcpHeader != null) {
                        add(
                            JsonObject().apply {
                                addProperty("type", "mkcp-legacy")
                                add(
                                    "settings",
                                    JsonObject().apply {
                                        addProperty("header", if (kcpHeader == "wechat-video") "wechat" else kcpHeader)
                                        if (kcpHeader == "dns" && host.isNotEmpty()) addProperty("value", host)
                                    },
                                )
                            },
                        )
                    }
                }
                stream.add("finalmask", JsonObject().apply { add("udp", udpMasks) })
            }

            "xdrive" -> {
                val xdriveSettings = bean.xdriveExtra?.trim()?.takeIf { it.isNotEmpty() }
                    ?.let { parseJsonObjectSafe(it) } ?: JsonObject()
                val svc = bean.xdriveService?.trim()?.takeIf { it.isNotEmpty() } ?: "google-drive"
                xdriveSettings.addProperty("service", if (svc == "Google Drive") "google-drive" else svc)
                if (path.isNotEmpty()) xdriveSettings.addProperty("remoteFolder", path)
                val secrets = bean.xdriveSecrets?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }
                if (!secrets.isNullOrEmpty()) {
                    xdriveSettings.add("secrets", JsonArray().apply { secrets.forEach { add(it) } })
                }
                stream.add("xdriveSettings", xdriveSettings)
            }
        }

        // Custom per-profile finalMask JSON overrides generated finalmask (matching v2rayNG)
        bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawFinalMask ->
            parseJsonElementSafe(rawFinalMask)?.let {
                stream.add("finalmask", it)
            }
        }

        return sniExt
    }

    private fun populateStandardTls(stream: JsonObject, bean: StandardV2RayBean, sniExt: String?) {
        val isReality = bean.security == "reality" || !bean.realityPubKey.isNullOrBlank()
        val security = when {
            isReality -> "reality"
            bean.security == "tls" -> "tls"
            else -> return
        }

        stream.addProperty("security", security)

        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: sniExt?.takeIf { it.isNotBlank() && !it.isIpAddress() }
            ?: bean.serverAddress?.takeIf { it.isNotBlank() && !it.isIpAddress() }

        val pinnedSha = bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }
        val wantRelaxedVerify = (bean.allowInsecure == true || DataStore.globalAllowInsecure) && pinnedSha.isNullOrEmpty()
        val fp = bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }
        val alpnList = bean.alpn
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }

        if (security == "reality") {
            val realitySettings = JsonObject().apply {
                addProperty("show", false)
                if (!sni.isNullOrBlank()) addProperty("serverName", sni)
                addProperty("fingerprint", fp ?: "chrome")
                addProperty("publicKey", bean.realityPubKey.trim())
                if (!bean.realityShortId.isNullOrBlank()) {
                    addProperty("shortId", bean.realityShortId.trim())
                }
                bean.realitySpiderX?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    addProperty("spiderX", it)
                }
                bean.mldsa65Verify?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    addProperty("mldsa65Verify", it)
                }
            }
            stream.add("realitySettings", realitySettings)
        } else {
            val tlsSettings = JsonObject().apply {
                if (!sni.isNullOrBlank() && bean.disableSNI != true) {
                    addProperty("serverName", sni)
                }
                if (!fp.isNullOrBlank()) {
                    addProperty("fingerprint", fp)
                }
                if (alpnList != null) {
                    add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
                }
                if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
                    addProperty("echConfigList", bean.echConfig.trim())
                }
                val vcn = bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }
                    ?: if (wantRelaxedVerify) buildRelaxedVerifyNames(sni, sniExt, bean.serverAddress) else null
                if (!vcn.isNullOrBlank()) {
                    addProperty("verifyPeerCertByName", vcn)
                }
                if (!pinnedSha.isNullOrBlank()) {
                    addProperty("pinnedPeerCertSha256", pinnedSha)
                }
                val certsArray = buildTlsCertificatesArray(bean.certificates, bean.clientCert, bean.clientKey)
                if (certsArray != null) {
                    add("certificates", certsArray)
                }
            }
            stream.add("tlsSettings", tlsSettings)
        }

        // Apply global Fragment + UDP Noise finalmask when enabled (exact match to v2rayNG CoreOutboundBuilder)
        if (bean.finalMask.isNullOrBlank()) {
            applyOutboundFragment(stream, security, bean)
        }
    }

    private fun applyOutboundFragment(stream: JsonObject, security: String, bean: StandardV2RayBean) {
        val profileEnabled = bean.tlsFragment == true
        if (!profileEnabled && !DataStore.xrayFragmentEnabled) return
        if (security != "tls" && security != "reality") return
        val dialerProxy = stream.getAsJsonObject("sockopt")?.get("dialerProxy")?.asString
        if (!dialerProxy.isNullOrBlank()) return

        var packets = (if (profileEnabled) bean.xrayFragmentPackets?.trim().orEmpty() else "")
            .ifBlank { DataStore.xrayFragmentPackets.trim() }
            .ifBlank { "tlshello" }
        if (security == "reality" && packets == "tlshello") {
            packets = "1-3"
        }
        val length = (if (profileEnabled) bean.xrayFragmentLength?.trim().orEmpty() else "")
            .ifBlank { DataStore.xrayFragmentLength.trim() }
            .ifBlank { "50-100" }
        val delay = (if (profileEnabled) bean.xrayFragmentInterval?.trim().orEmpty() else "")
            .ifBlank { DataStore.xrayFragmentInterval.trim() }
            .ifBlank { "10-20" }
        val maxSplit = (if (profileEnabled) bean.xrayFragmentMaxSplit?.trim().orEmpty() else "")
            .ifBlank { DataStore.xrayFragmentMaxSplit.trim() }
            .ifBlank { "10" }

        val fragmentMask = JsonObject().apply {
            addProperty("type", "fragment")
            add(
                "settings",
                JsonObject().apply {
                    addProperty("packets", packets)
                    addProperty("length", length)
                    addProperty("delay", delay)
                    addProperty("maxSplit", maxSplit)
                },
            )
        }

        val noiseMask = JsonObject().apply {
            addProperty("type", "noise")
            add(
                "settings",
                JsonObject().apply {
                    add(
                        "noise",
                        JsonArray().apply {
                            add(
                                JsonObject().apply {
                                    addProperty("rand", "10-20")
                                    addProperty("delay", "10-16")
                                },
                            )
                        },
                    )
                },
            )
        }

        val finalMaskObj = stream.get("finalmask")?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()

        fun appendIfEmpty(scope: String, mask: JsonObject) {
            val current = finalMaskObj.get(scope)
            if (current != null && current.isJsonArray && current.asJsonArray.size() > 0) return
            finalMaskObj.add(scope, JsonArray().apply { add(mask) })
        }
        appendIfEmpty("tcp", fragmentMask)
        appendIfEmpty("udp", noiseMask)
        stream.add("finalmask", finalMaskObj)
    }

    private fun applyGlobalMuxSettings(outbound: JsonObject, bean: AbstractBean) {
        val protocol = outbound.get("protocol")?.asString.orEmpty().lowercase()
        if (protocol != "vless" && protocol != "vmess") return
        val network = outbound.getAsJsonObject("streamSettings")?.get("network")?.asString.orEmpty().lowercase()
        val isXdrive = network == "xdrive"
        if (network == "xhttp" || !(DataStore.xrayMuxEnabled || isXdrive)) return

        var concurrency = (DataStore.xrayMuxConcurrency.trim().toIntOrNull() ?: 8).coerceIn(0, 1024)
        val xudpConcurrency = (DataStore.xrayMuxXudpConcurrency.trim().toIntOrNull() ?: 8).coerceIn(0, 1024)
        var xudpQuic = DataStore.xrayMuxXudpQuic.trim().ifBlank { "skip" }
        if (isXdrive) {
            if (xudpQuic == "skip") xudpQuic = "reject"
            if (concurrency == 0) concurrency = 8
        } else if (protocol == "vless" && bean is VMessBean && !bean.encryption.isNullOrBlank() && bean.encryption != "none") {
            concurrency = 0
        }
        if (concurrency == 0 && xudpConcurrency == 0) return

        outbound.getAsJsonObject("settings")?.add(
            "multiplex",
            JsonObject().apply {
                addProperty("concurrency", concurrency)
                addProperty("xudpConcurrency", xudpConcurrency)
                addProperty("xudpProxyUDP443", xudpQuic)
            },
        )
    }

    private fun applySockoptSettings(outbound: JsonObject, bean: AbstractBean) {
        val sockopt = JsonObject()
        if (targetAddress(bean) != LOCALHOST) {
            val strategy = when (DataStore.ipv6Mode) {
                IPv6Mode.DISABLE -> "UseIPv4"
                IPv6Mode.ONLY -> "UseIPv6"
                IPv6Mode.PREFER -> "UseIP"
                else -> "AsIs"
            }
            if (strategy != "AsIs") {
                sockopt.addProperty("domainStrategy", strategy)
            }
        }

        if (bean.disableTcpKeepAlive != true) {
            val idleSec = parseSeconds(bean.tcpKeepAlive)
            val intervalSec = parseSeconds(bean.tcpKeepAliveInterval)
            if (idleSec != null && idleSec > 0) {
                sockopt.addProperty("tcpKeepAliveIdle", idleSec)
            }
            if (intervalSec != null && intervalSec > 0) {
                sockopt.addProperty("tcpKeepAliveInterval", intervalSec)
            }
        }

        if (sockopt.size() > 0) {
            val stream = outbound.getAsJsonObject("streamSettings") ?: JsonObject().also {
                outbound.add("streamSettings", it)
            }
            val existing = stream.getAsJsonObject("sockopt")
            if (existing != null) {
                for ((k, v) in sockopt.entrySet()) {
                    existing.add(k, v)
                }
            } else {
                stream.add("sockopt", sockopt)
            }
        }
    }

    private fun buildRelaxedVerifyNames(sni: String?, host: String?, serverAddress: String?): String? {
        val names = linkedSetOf<String>()
        listOf(sni, host, serverAddress).forEach { raw ->
            val clean = raw?.trim().orEmpty()
            if (clean.isNotEmpty() && !clean.isIpAddress()) {
                names.add(clean)
            }
        }
        return if (names.size > 1) names.joinToString(",") else null
    }

    private fun buildTlsCertificatesArray(caPem: String?, clientCertPem: String?, clientKeyPem: String?): JsonArray? {
        val arr = JsonArray()
        val caLines = caPem?.trim()?.takeIf { it.isNotEmpty() }?.lines()
        if (!caLines.isNullOrEmpty()) {
            arr.add(
                JsonObject().apply {
                    addProperty("usage", "verify")
                    add("certificate", JsonArray().apply { caLines.forEach { add(it) } })
                },
            )
        }
        val certLines = clientCertPem?.trim()?.takeIf { it.isNotEmpty() }?.lines()
        val keyLines = clientKeyPem?.trim()?.takeIf { it.isNotEmpty() }?.lines()
        if (!certLines.isNullOrEmpty() && !keyLines.isNullOrEmpty()) {
            arr.add(
                JsonObject().apply {
                    addProperty("usage", "encipherment")
                    add("certificate", JsonArray().apply { certLines.forEach { add(it) } })
                    add("key", JsonArray().apply { keyLines.forEach { add(it) } })
                },
            )
        }
        return if (arr.size() > 0) arr else null
    }

    private fun normalizePortHoppingInterval(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "30"
        trimmed.toIntOrNull()?.let { return if (it < 5) "30" else it.toString() }
        val parts = trimmed.split("-")
        if (parts.size == 2) {
            val start = parts[0].trim().toIntOrNull()
            val end = parts[1].trim().toIntOrNull()
            if (start != null && end != null) {
                val minStart = maxOf(5, start)
                val minEnd = maxOf(minStart, end)
                return "$minStart-$minEnd"
            }
        }
        return "30"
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

    private fun parseJsonElementSafe(raw: String): JsonElement? = runCatching {
        JsonParser.parseString(raw)
    }.getOrNull()

    private fun parseWireGuardReservedBytes(raw: String?): List<Int>? {
        val trimmed = raw?.trim()?.removePrefix("[")?.removeSuffix("]")?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val asInts = trimmed.split(",").mapNotNull { it.trim().toIntOrNull() }
        if (asInts.size == 3 && asInts.all { it in 0..255 }) {
            return asInts
        }
        return runCatching {
            val decoded = android.util.Base64.decode(trimmed, android.util.Base64.DEFAULT)
            if (decoded.size == 3) decoded.map { it.toInt() and 0xFF } else null
        }.getOrNull()
    }

    private fun parseJsonObjectSafe(raw: String): JsonObject? = parseJsonElementSafe(raw)?.takeIf { it.isJsonObject }?.asJsonObject
}
