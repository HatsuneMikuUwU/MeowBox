package io.nekohasekai.sagernet.xray

import io.nekohasekai.sagernet.database.preference.RoomPreferenceDataStore
import io.nekohasekai.sagernet.ktx.boolean
import io.nekohasekai.sagernet.ktx.string
import io.nekohasekai.sagernet.ktx.stringToInt

object XrayDataStore {

    val configurationStore = RoomPreferenceDataStore(XrayDatabase.kvPairDao)

    var xrayLogLevel by configurationStore.string(XrayKeys.XRAY_LOG_LEVEL) { "warning" }
    var xrayFallbackDns by configurationStore.string(XrayKeys.XRAY_FALLBACK_DNS) { "1.1.1.1,8.8.8.8" }
    var xrayPolicyHandshake by configurationStore.stringToInt(XrayKeys.XRAY_POLICY_HANDSHAKE) { 4 }
    var xrayPolicyConnIdle by configurationStore.stringToInt(XrayKeys.XRAY_POLICY_CONN_IDLE) { 300 }
    var xraySniffingEnabled by configurationStore.boolean(XrayKeys.XRAY_SNIFFING_ENABLED) { true }
    var xrayRouteOnlyEnabled by configurationStore.boolean(XrayKeys.XRAY_ROUTE_ONLY_ENABLED) { true }
    var xrayMuxEnabled by configurationStore.boolean(XrayKeys.XRAY_MUX_ENABLED) { false }
    var xrayMuxConcurrency by configurationStore.string(XrayKeys.XRAY_MUX_CONCURRENCY) { "8" }
    var xrayMuxXudpConcurrency by configurationStore.string(XrayKeys.XRAY_MUX_XUDP_CONCURRENCY) { "8" }
    var xrayMuxXudpQuic by configurationStore.string(XrayKeys.XRAY_MUX_XUDP_QUIC) { "skip" }
    var xrayFragmentEnabled by configurationStore.boolean(XrayKeys.XRAY_FRAGMENT_ENABLED) { false }
    var xrayFragmentPackets by configurationStore.string(XrayKeys.XRAY_FRAGMENT_PACKETS) { "tlshello" }
    var xrayFragmentLength by configurationStore.string(XrayKeys.XRAY_FRAGMENT_LENGTH) { "50-100" }
    var xrayFragmentInterval by configurationStore.string(XrayKeys.XRAY_FRAGMENT_INTERVAL) { "10-20" }
    var xrayFragmentMaxSplit by configurationStore.string(XrayKeys.XRAY_FRAGMENT_MAXSPLIT) { "10" }
    var xrayWsHeartbeat by configurationStore.stringToInt(XrayKeys.XRAY_WS_HEARTBEAT) { 0 }
    var xrayTlsSessionResumption by configurationStore.boolean(XrayKeys.XRAY_TLS_SESSION_RESUMPTION) { false }
    var xrayTcpKeepAliveIdle by configurationStore.stringToInt(XrayKeys.XRAY_TCP_KEEP_ALIVE_IDLE) { 0 }
    var xrayTcpKeepAliveInterval by configurationStore.stringToInt(XrayKeys.XRAY_TCP_KEEP_ALIVE_INTERVAL) { 0 }
    var xrayDnsLog by configurationStore.boolean(XrayKeys.XRAY_DNS_LOG) { false }
    var xrayMaskAddress by configurationStore.string(XrayKeys.XRAY_MASK_ADDRESS) { "" }
    var xrayRoutingDomainStrategy by configurationStore.string(XrayKeys.XRAY_ROUTING_DOMAIN_STRATEGY) { "AsIs" }
    var xraySocksUdp by configurationStore.boolean(XrayKeys.XRAY_SOCKS_UDP) { true }
    var xrayDnsHosts by configurationStore.string(XrayKeys.XRAY_DNS_HOSTS) { "" }
    var xrayHysteriaPortHoppingInterval by configurationStore.string(XrayKeys.XRAY_HYSTERIA_PORT_HOPPING_INTERVAL) { "30" }
    var xraySockoptDomainStrategy by configurationStore.string(XrayKeys.XRAY_SOCKOPT_DOMAIN_STRATEGY) { "" }
    var xrayPolicyUplinkOnly by configurationStore.stringToInt(XrayKeys.XRAY_POLICY_UPLINK_ONLY) { 1 }
    var xrayPolicyDownlinkOnly by configurationStore.stringToInt(XrayKeys.XRAY_POLICY_DOWNLINK_ONLY) { 1 }
    var xrayPolicyBufferSize by configurationStore.stringToInt(XrayKeys.XRAY_POLICY_BUFFER_SIZE) { 0 }
    var xrayDnsQueryStrategy by configurationStore.string(XrayKeys.XRAY_DNS_QUERY_STRATEGY) { "UseIP" }
    var xrayDnsDisableCache by configurationStore.boolean(XrayKeys.XRAY_DNS_DISABLE_CACHE) { false }
    var xrayDnsServeStale by configurationStore.boolean(XrayKeys.XRAY_DNS_SERVE_STALE) { false }
    var xrayDnsEnableParallelQuery by configurationStore.boolean(XrayKeys.XRAY_DNS_ENABLE_PARALLEL_QUERY) { false }
    var xrayDnsClientIp by configurationStore.string(XrayKeys.XRAY_DNS_CLIENT_IP) { "" }
    var xraySniffingMetadataOnly by configurationStore.boolean(XrayKeys.XRAY_SNIFFING_METADATA_ONLY) { false }
    var xraySniffingDomainsExcluded by configurationStore.string(XrayKeys.XRAY_SNIFFING_DOMAINS_EXCLUDED) { "" }
    var xrayNoiseRand by configurationStore.string(XrayKeys.XRAY_NOISE_RAND) { "10-20" }
    var xrayNoiseDelay by configurationStore.string(XrayKeys.XRAY_NOISE_DELAY) { "10-16" }
    var xrayTlsMinVersion by configurationStore.string(XrayKeys.XRAY_TLS_MIN_VERSION) { "" }
    var xrayTlsMaxVersion by configurationStore.string(XrayKeys.XRAY_TLS_MAX_VERSION) { "" }
    var xrayTlsUseSystemCa by configurationStore.boolean(XrayKeys.XRAY_TLS_USE_SYSTEM_CA) { false }
    var xrayTlsDisableSystemRoot by configurationStore.boolean(XrayKeys.XRAY_TLS_DISABLE_SYSTEM_ROOT) { false }
    var xraySockoptTfo by configurationStore.boolean(XrayKeys.XRAY_SOCKOPT_TFO) { false }
    var xraySockoptMptcp by configurationStore.boolean(XrayKeys.XRAY_SOCKOPT_MPTCP) { false }
    var xraySockoptCongestion by configurationStore.string(XrayKeys.XRAY_SOCKOPT_CONGESTION) { "" }
    var xraySockoptTcpUserTimeout by configurationStore.stringToInt(XrayKeys.XRAY_SOCKOPT_TCP_USER_TIMEOUT) { 0 }
    var xraySockoptTcpMaxSeg by configurationStore.stringToInt(XrayKeys.XRAY_SOCKOPT_TCP_MAX_SEG) { 0 }
    var xraySockoptTcpWindowClamp by configurationStore.stringToInt(XrayKeys.XRAY_SOCKOPT_TCP_WINDOW_CLAMP) { 0 }
    var xraySockoptHappyEyeballs by configurationStore.boolean(XrayKeys.XRAY_SOCKOPT_HAPPY_EYEBALLS) { false }
    var xraySockoptHeTryDelay by configurationStore.stringToInt(XrayKeys.XRAY_SOCKOPT_HE_TRY_DELAY) { 0 }
    var xraySockoptHePrioritizeIpv6 by configurationStore.boolean(XrayKeys.XRAY_SOCKOPT_HE_PRIORITIZE_IPV6) { false }
    var xraySockoptHeInterleave by configurationStore.stringToInt(XrayKeys.XRAY_SOCKOPT_HE_INTERLEAVE) { 1 }
    var xraySockoptHeMaxConcurrent by configurationStore.stringToInt(XrayKeys.XRAY_SOCKOPT_HE_MAX_CONCURRENT) { 4 }
}
