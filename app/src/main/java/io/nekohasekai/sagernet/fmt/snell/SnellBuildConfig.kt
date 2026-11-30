package io.nekohasekai.sagernet.fmt.snell


import moe.matsuri.nb4a.SingBoxOptions

fun buildSingBoxOutboundSnellBean(bean: SnellBean): SingBoxOptions.Outbound_SnellOptions {
    val coreVersion = if (bean.version == 6) 6 else 4
    return SingBoxOptions.Outbound_SnellOptions().apply {
        type = "snell"
        server = bean.serverAddress
        server_port = bean.serverPort
        psk = bean.psk
        if (!bean.userKey.isNullOrBlank()) {
            userkey = bean.userKey
        }
        version = coreVersion

        if (bean.network != null && bean.network.isNotBlank()) {
            network = bean.network
        }

        if (coreVersion == 6) {
            if (!bean.mode.isNullOrBlank() && bean.mode != "default") {
                mode = bean.mode
            }
            // quic_proxy_mode is not a field in upstream sing-box 1.15 SnellOutboundOptions
        } else if (bean.obfsMode != null && bean.obfsMode.isNotBlank()) {
            obfs_mode = if (bean.obfsMode == "tls") "" else bean.obfsMode
            if (obfs_mode.isNotBlank() && bean.obfsHost != null && bean.obfsHost.isNotBlank()) {
                obfs_host = bean.obfsHost
            }
        }

        if (bean.reuse != null && bean.reuse) {
            this.reuse = true
        }
    }
}
