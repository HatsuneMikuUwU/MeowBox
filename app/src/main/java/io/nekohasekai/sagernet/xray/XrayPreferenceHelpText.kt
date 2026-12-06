package io.nekohasekai.sagernet.xray

import androidx.annotation.StringRes
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R

@StringRes
fun resolveXrayPreferenceHelpRes(key: String): Int? = when (key) {
    // Xray-core Settings
    Key.XRAY_HYSTERIA_PORT_HOPPING_INTERVAL -> R.string.xray_pref_help_hysteria_port_hopping_interval
    Key.XRAY_MUX_CONCURRENCY -> R.string.xray_pref_help_mux_concurrency
    Key.XRAY_MUX_XUDP_CONCURRENCY -> R.string.xray_pref_help_mux_xudp_concurrency
    Key.XRAY_FRAGMENT_LENGTH -> R.string.xray_pref_help_fragment_length
    Key.XRAY_FRAGMENT_INTERVAL -> R.string.xray_pref_help_fragment_interval
    Key.XRAY_FRAGMENT_MAXSPLIT -> R.string.xray_pref_help_fragment_maxsplit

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
