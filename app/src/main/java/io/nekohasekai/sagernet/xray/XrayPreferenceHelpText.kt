package io.nekohasekai.sagernet.xray

import androidx.annotation.StringRes
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R

@StringRes
fun resolveXrayPreferenceHelpRes(key: String): Int? = when (key) {
    // Xray-core Settings (Policy)
    XrayKeys.XRAY_POLICY_HANDSHAKE -> R.string.xray_pref_help_policy_handshake
    XrayKeys.XRAY_POLICY_CONN_IDLE -> R.string.xray_pref_help_policy_conn_idle
    XrayKeys.XRAY_POLICY_UPLINK_ONLY -> R.string.xray_pref_help_policy_uplink_only
    XrayKeys.XRAY_POLICY_DOWNLINK_ONLY -> R.string.xray_pref_help_policy_downlink_only
    XrayKeys.XRAY_POLICY_BUFFER_SIZE -> R.string.xray_pref_help_policy_buffer_size

    // Xray-core Settings (DNS)
    XrayKeys.XRAY_FALLBACK_DNS -> R.string.xray_pref_help_fallback_dns
    XrayKeys.XRAY_DNS_CLIENT_IP -> R.string.xray_pref_help_dns_client_ip
    XrayKeys.XRAY_DNS_HOSTS -> R.string.xray_pref_help_dns_hosts

    // Xray-core Settings (Sniffing)
    XrayKeys.XRAY_SNIFFING_DOMAINS_EXCLUDED -> R.string.xray_pref_help_sniffing_domains_excluded

    // Xray-core Settings (Mux)
    XrayKeys.XRAY_MUX_CONCURRENCY -> R.string.xray_pref_help_mux_concurrency
    XrayKeys.XRAY_MUX_XUDP_CONCURRENCY -> R.string.xray_pref_help_mux_xudp_concurrency

    // Xray-core Settings (Fragment & Noise)
    XrayKeys.XRAY_FRAGMENT_LENGTH -> R.string.xray_pref_help_fragment_length
    XrayKeys.XRAY_FRAGMENT_INTERVAL -> R.string.xray_pref_help_fragment_interval
    XrayKeys.XRAY_FRAGMENT_MAXSPLIT -> R.string.xray_pref_help_fragment_maxsplit
    XrayKeys.XRAY_NOISE_RAND -> R.string.xray_pref_help_noise_rand
    XrayKeys.XRAY_NOISE_DELAY -> R.string.xray_pref_help_noise_delay

    // Xray-core Settings (Transport & TLS)
    XrayKeys.XRAY_WS_HEARTBEAT -> R.string.xray_pref_help_ws_heartbeat
    XrayKeys.XRAY_HYSTERIA_PORT_HOPPING_INTERVAL -> R.string.xray_pref_help_hysteria_port_hopping_interval

    // Xray-core Settings (Socket Options)
    XrayKeys.XRAY_TCP_KEEP_ALIVE_IDLE -> R.string.xray_pref_help_tcp_keep_alive_idle
    XrayKeys.XRAY_TCP_KEEP_ALIVE_INTERVAL -> R.string.xray_pref_help_tcp_keep_alive_interval
    XrayKeys.XRAY_SOCKOPT_TCP_USER_TIMEOUT -> R.string.xray_pref_help_sockopt_tcp_user_timeout
    XrayKeys.XRAY_SOCKOPT_TCP_MAX_SEG -> R.string.xray_pref_help_sockopt_tcp_max_seg
    XrayKeys.XRAY_SOCKOPT_TCP_WINDOW_CLAMP -> R.string.xray_pref_help_sockopt_tcp_window_clamp
    XrayKeys.XRAY_SOCKOPT_HE_TRY_DELAY -> R.string.xray_pref_help_sockopt_he_try_delay
    XrayKeys.XRAY_SOCKOPT_HE_INTERLEAVE -> R.string.xray_pref_help_sockopt_he_interleave
    XrayKeys.XRAY_SOCKOPT_HE_MAX_CONCURRENT -> R.string.xray_pref_help_sockopt_he_max_concurrent

    // Per-profile Xray fields
    Key.XHTTP_EXTRA -> R.string.xray_pref_help_xhttp_extra
    Key.KCP_MTU -> R.string.xray_pref_help_kcp_mtu
    Key.KCP_TTI -> R.string.xray_pref_help_kcp_tti
    Key.XDRIVE_SECRETS -> R.string.xray_pref_help_xdrive_secrets
    Key.XDRIVE_EXTRA -> R.string.xray_pref_help_xdrive_extra
    Key.VLESS_ENCRYPTION -> R.string.xray_pref_help_vless_encryption
    Key.REALITY_SPIDER_X -> R.string.xray_pref_help_reality_spider_x
    Key.MLDSA65_VERIFY -> R.string.xray_pref_help_mldsa65_verify
    Key.VERIFY_PEER_CERT_BY_NAME -> R.string.xray_pref_help_verify_peer_cert_by_name
    Key.FINAL_MASK -> R.string.xray_pref_help_final_mask
    Key.OBFS_MIN_PACKET_SIZE, Key.OBFS_MAX_PACKET_SIZE -> R.string.xray_pref_help_obfs_packet_size
    Key.REMOTE_DNS_PROFILE -> R.string.xray_pref_help_remote_dns_profile
    Key.REQUEST_HOST -> R.string.xray_pref_help_request_host
    Key.WARP_PRIVATE_KEY, Key.WARP_PUBLIC_KEY -> R.string.xray_pref_help_warp_keys

    else -> null
}
