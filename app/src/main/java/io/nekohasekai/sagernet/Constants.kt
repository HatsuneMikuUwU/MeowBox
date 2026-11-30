package io.nekohasekai.sagernet

const val CONNECTION_TEST_URL = "http://www.gstatic.com/generate_204"

object Key {

    const val DB_PUBLIC = "configuration.db"
    const val DB_PROFILE = "sager_net.db"

    const val PERSIST_ACROSS_REBOOT = "isAutoConnect"

    const val CLEAR_CACHE = "clearCache"

    const val APP_EXPERT = "isExpert"
    const val APP_LANGUAGE = "appLanguage"
    const val SERVICE_MODE = "serviceMode"
    const val MODE_VPN = "vpn"
    const val MODE_PROXY = "proxy"
    const val MODE_ROOT = "root"
    const val ROOT_LAN_SHARING = "rootLanSharing"

    const val GLOBAL_CUSTOM_CONFIG = "globalCustomConfig"

    const val REMOTE_DNS = "remoteDns"
    const val DIRECT_DNS = "directDns"
    const val ENABLE_DNS_ROUTING = "enableDnsRouting"
    const val ENABLE_FAKEDNS = "enableFakeDns"

    const val IPV6_MODE = "ipv6Mode"

    const val PROXY_APPS = "proxyApps"
    const val BYPASS_MODE = "bypassMode"
    const val INDIVIDUAL = "individual"
    const val METERED_NETWORK = "meteredNetwork"

    const val TRAFFIC_SNIFFING = "trafficSniffing"
    const val RESOLVE_DESTINATION = "resolveDestination"

    const val BYPASS_LAN = "bypassLan"
    const val BYPASS_LAN_IN_CORE = "bypassLanInCore"
    const val CONCURRENT_DIAL = "concurrentDial"

    const val MIXED_PORT = "mixedPort"
    const val MIXED_SECRET = "mixedSecret" // storage key for the generated inbound secret
    const val MIXED_USERNAME = "neko" // default username presented to the authed mixed inbound
    const val MIXED_USERNAME_PREF = "mixedUsername" // storage key for the inbound username
    const val ALLOW_ACCESS = "allowAccess"
    const val SPEED_INTERVAL = "speedInterval"
    const val SHOW_DIRECT_SPEED = "showDirectSpeed"

    const val APPEND_HTTP_PROXY = "appendHttpProxy"
    const val HTTP_PROXY_BYPASS = "httpProxyBypass"
    const val DNS_HOSTS = "dnsHosts"
    const val DNS_CACHE = "dnsCache"
    const val DNS_OPTIMISTIC = "dnsOptimistic"
    const val DNS_CACHE_CAPACITY = "dnsCacheCapacity"
    const val DNS_QUERY_TIMEOUT = "dnsQueryTimeout"
    const val DNS_BLOCK_AAAA = "dnsBlockAAAA"
    const val DNS_BLOCK_HTTPS = "dnsBlockHttps"
    const val DNS_SYSTEM_HOSTS = "dnsSystemHosts"
    const val BOOTSTRAP_DNS = "bootstrapDns"
    const val UDP_TIMEOUT = "udpTimeout"
    const val CORE_TLS_FRAGMENT_MODE = "coreTlsFragmentMode"
    const val CORE_TLS_FRAGMENT_DELAY = "coreTlsFragmentDelay"
    const val DEFAULT_FINGERPRINT = "defaultFingerprint"
    const val CORE_CACHE_FILE = "coreCacheFile"
    const val TUN_DNS_MODE = "tunDnsMode"
    const val PREVIEW_TLS_CERT_SHA256 = "previewTlsCertSha256"
    const val STRICT_ROUTE = "strictRoute"

    const val CONNECTION_TEST_URL = "connectionTestURL"
    const val CONNECTION_TEST_TIMEOUT = "connectionTestTimeout"
    const val CONNECTION_TEST_CONCURRENT = "connectionTestConcurrent"

    const val NETWORK_CHANGE_RESET_CONNECTIONS = "networkChangeResetConnections"
    const val WAKE_RESET_CONNECTIONS = "wakeResetConnections"
    const val RULES_PROVIDER = "rulesProvider"
    const val LOG_LEVEL = "logLevel"
    const val LOG_BUF_SIZE = "logBufSize"
    const val MTU = "mtu"

    const val RULES_GEOSITE_URL = "rulesGeositeUrl"
    const val RULES_GEOIP_URL = "rulesGeoipUrl"
    const val RULES_UPDATE_INTERVAL = "rulesUpdateInterval"

    // Protocol Settings
    const val GLOBAL_ALLOW_INSECURE = "globalAllowInsecure"

    const val ACQUIRE_WAKE_LOCK = "acquireWakeLock"
    const val HIDE_FROM_RECENT_APPS = "hideFromRecentApps"
    const val GROUP_LAYOUT_MODE = "groupLayoutMode"
    const val PROFILE_CARD_STYLE = "profileCardStyle"

    const val ALLOW_INSECURE_ON_REQUEST = "allowInsecureOnRequest"

    const val TUN_IMPLEMENTATION = "tunImplementation"
    const val ENABLE_HEV_TUN = "enableHevTun"
    const val PROFILE_TRAFFIC_STATISTICS = "profileTrafficStatistics"

    const val PROFILE_DIRTY = "profileDirty"
    const val PROFILE_ID = "profileId"
    const val PROFILE_NAME = "profileName"
    const val PROFILE_GROUP = "profileGroup"
    const val PROFILE_CURRENT = "profileCurrent"

    const val SERVER_ADDRESS = "serverAddress"
    const val SERVER_PORT = "serverPort"
    const val SERVER_USERNAME = "serverUsername"
    const val SERVER_PASSWORD = "serverPassword"
    const val SERVER_METHOD = "serverMethod"
    const val SERVER_PASSWORD1 = "serverPassword1"

    const val PROTOCOL_VERSION = "protocolVersion"

    const val SERVER_PROTOCOL = "serverProtocol"
    const val SERVER_OBFS = "serverObfs"

    const val SERVER_PROTOCOL_PARAM = "serverProtocolParam"
    const val SERVER_OBFS_PARAM = "serverObfsParam"

    const val SERVER_NETWORK = "serverNetwork"
    const val SERVER_HOST = "serverHost"
    const val SERVER_PATH = "serverPath"
    const val SERVER_SNI = "serverSNI"
    const val SERVER_ENCRYPTION = "serverEncryption"
    const val SERVER_ALPN = "serverALPN"
    const val SERVER_CERTIFICATES = "serverCertificates"
    const val SERVER_MTU = "serverMTU"

    const val SERVER_CONFIG = "serverConfig"
    const val SERVER_CUSTOM = "serverCustom"
    const val SERVER_CUSTOM_OUTBOUND = "serverCustomOutbound"

    const val SERVER_SECURITY_CATEGORY = "serverSecurityCategory"
    const val SERVER_TLS_CAMOUFLAGE_CATEGORY = "serverTlsCamouflageCategory"
    const val SERVER_ECH_CATEORY = "serverECHCategory"
    const val SERVER_WS_CATEGORY = "serverWsCategory"
    const val SERVER_SS_CATEGORY = "serverSsCategory"
    const val SERVER_HEADERS = "serverHeaders"
    const val SERVER_ALLOW_INSECURE = "serverAllowInsecure"

    const val SERVER_AUTH_TYPE = "serverAuthType"
    const val SERVER_UPLOAD_SPEED = "serverUploadSpeed"
    const val SERVER_DOWNLOAD_SPEED = "serverDownloadSpeed"
    const val SERVER_STREAM_RECEIVE_WINDOW = "serverStreamReceiveWindow"
    const val SERVER_CONNECTION_RECEIVE_WINDOW = "serverConnectionReceiveWindow"
    const val SERVER_DISABLE_MTU_DISCOVERY = "serverDisableMtuDiscovery"
    const val SERVER_HOP_INTERVAL = "hopInterval"

    const val SERVER_PRIVATE_KEY = "serverPrivateKey"
    const val SERVER_INSECURE_CONCURRENCY = "serverInsecureConcurrency"

    const val SERVER_UDP_RELAY_MODE = "serverUDPRelayMode"
    const val SERVER_CONGESTION_CONTROLLER = "serverCongestionController"
    const val SERVER_DISABLE_SNI = "serverDisableSNI"
    const val SERVER_REDUCE_RTT = "serverReduceRTT"

    const val SERVER_USER_ID = "serverUserId"
    const val SERVER_PINNED_CERT_CHAIN_SHA256 = "serverPinnedCertChainSha256"

    const val ROUTE_NAME = "routeName"
    const val ROUTE_DOMAIN = "routeDomain"
    const val ROUTE_IP = "routeIP"
    const val ROUTE_PORT = "routePort"
    const val ROUTE_SOURCE_PORT = "routeSourcePort"
    const val ROUTE_NETWORK = "routeNetwork"
    const val ROUTE_SOURCE = "routeSource"
    const val ROUTE_PROTOCOL = "routeProtocol"
    const val ROUTE_RULESET = "routeRuleset"
    const val ROUTE_OUTBOUND = "routeOutbound"
    const val ROUTE_PACKAGES = "routePackages"

    const val GROUP_NAME = "groupName"
    const val GROUP_TYPE = "groupType"
    const val GROUP_ORDER = "groupOrder"
    const val GROUP_IS_SELECTOR = "groupIsSelector"
    const val GROUP_FRONT_PROXY = "groupFrontProxy"
    const val GROUP_LANDING_PROXY = "groupLandingProxy"

    const val GROUP_SUBSCRIPTION = "groupSubscription"
    const val SUBSCRIPTION_LINK = "subscriptionLink"
    const val SUBSCRIPTION_FORCE_RESOLVE = "subscriptionForceResolve"
    const val SUBSCRIPTION_DEDUPLICATION = "subscriptionDeduplication"
    const val SUBSCRIPTION_UPDATE = "subscriptionUpdate"
    const val SUBSCRIPTION_UPDATE_WHEN_CONNECTED_ONLY = "subscriptionUpdateWhenConnectedOnly"
    const val SUBSCRIPTION_USER_AGENT = "subscriptionUserAgent"
    const val SUBSCRIPTION_AUTO_UPDATE = "subscriptionAutoUpdate"
    const val SUBSCRIPTION_AUTO_UPDATE_DELAY = "subscriptionAutoUpdateDelay"
    const val SUBSCRIPTION_FILTER_MODE = "subscriptionFilterMode"
    const val SUBSCRIPTION_FILTER_REGEX = "subscriptionFilterRegex"
    const val SUBSCRIPTION_SERVER_DNS = "subscriptionServerDns"
    const val SUBSCRIPTION_HWID_ENABLED = "subscriptionHwidEnabled"
    const val SUBSCRIPTION_SPOOF_APP = "subscriptionSpoofApp"
    const val SUBSCRIPTION_HWID = "subscriptionHwid"
    const val SUBSCRIPTION_SPOOF_DEVICE = "subscriptionSpoofDevice"
    const val SUBSCRIPTION_DEVICE_PRESET = "subscriptionDevicePreset"
    const val SUBSCRIPTION_DEVICE_HEADERS = "subscriptionDeviceHeaders"

    //

    const val APP_TLS_VERSION = "appTLSVersion"
    const val ENABLE_CLASH_API = "enableClashAPI"

    const val ENABLE_TLS_FRAGMENT = "enableTLSFragment"

    const val FRAGMENT_LENGTH = "fragmentLength"
    const val FRAGMENT_INTERVAL = "fragmentInterval"

    const val WEBDAV_SERVER = "webdavServer"
    const val WEBDAV_USERNAME = "webdavUsername"
    const val WEBDAV_PASSWORD = "webdavPassword"
    const val WEBDAV_PATH = "webdavPath"

    const val GLOBAL_MODE = "globalMode"

    // husi-dev ported sing-box settings
    const val FAKE_DNS_FOR_ALL = "fakeDnsForAll"
    const val FAKE_DNS_RANGE_4 = "fakeDnsRange4"
    const val FAKE_DNS_RANGE_6 = "fakeDnsRange6"
    const val DOMAIN_STRATEGY_FOR_DIRECT = "domainStrategyForDirect"
    const val LOCAL_DNS_PORT = "localDnsPort"
    const val NETWORK_STRATEGY = "networkStrategy"
    const val NETWORK_PREFERRED_INTERFACES = "networkPreferredInterfaces"
    const val NTP_ENABLE = "ntpEnable"
    const val NTP_ADDRESS = "ntpAddress"
    const val NTP_PORT = "ntpPort"
    const val NTP_INTERVAL = "ntpInterval"
    const val DISABLE_TCP_KEEP_ALIVE = "disableTcpKeepAlive"
    const val TCP_KEEP_ALIVE_IDLE = "tcpKeepAliveIdle"
    const val TCP_KEEP_ALIVE_INTERVAL = "tcpKeepAliveInterval"
    const val DEBUG_LISTEN = "debugListen"
    const val ALLOW_APPS_BYPASS_VPN = "allowAppsBypassVpn"
    const val VPN_SESSION_NAME = "vpnSessionName"
    const val SHOW_GROUP_IN_NOTIFICATION = "showGroupInNotification"
    const val ALWAYS_SHOW_ADDRESS = "alwaysShowAddress"
    const val BLURRED_ADDRESS = "blurredAddress"
    const val PRIVACY_MODE = "privacyMode"
    const val LOG_MAX_LINE = "logMaxLine"
    const val CUSTOM_PLUGIN_PREFIX = "customPluginPrefix"
    const val APPROVED_CUSTOM_PLUGIN_IDS = "approvedCustomPluginIds"
    const val PROVIDER_HYSTERIA2 = "providerHysteria2"
    const val PROVIDER_JUICITY = "providerJuicity"
    const val PROVIDER_NAIVE = "providerNaive"
    const val UPLOAD_SPEED = "uploadSpeed"
    const val DOWNLOAD_SPEED = "downloadSpeed"
    const val SECURITY_ADVISORY = "securityAdvisory"
    const val DNS_OPTIMISTIC_CACHE = "dnsOptimisticCache"
    const val MDNS_INTERFACES = "mdnsInterfaces"
    const val DEFAULT_UPLOAD_SPEED = "defaultUploadSpeed"
    const val DEFAULT_DOWNLOAD_SPEED = "defaultDownloadSpeed"
    const val CERT_PROVIDER = "certProvider"
    const val CONNECTION_TEST_UNIFIED_DELAY = "connectionTestUnifiedDelay"
    const val CONNECTION_TEST_IGNORE_HANDSHAKE_TIME = "connectionTestIgnoreHandshakeTime"
    const val IP_TEST_SERVERS = "ipTestServers"
    const val AUTO_DETECT_IP = "autoDetectIP"
}

object TunImplementation {
    const val GVISOR = 0
    const val SYSTEM = 1
    const val MIXED = 2
}

object IPv6Mode {
    const val DISABLE = 0
    const val ENABLE = 1
    const val PREFER = 2
    const val ONLY = 3
}

object GroupType {
    const val BASIC = 0
    const val SUBSCRIPTION = 1
}

object SpoofApp {
    const val NONE = 0
    const val HAPP = 1
    const val V2RAY_TUN = 2
    const val INCY = 3
}

object GroupOrder {
    const val ORIGIN = 0
    const val BY_NAME = 1
    const val BY_DELAY = 2
}

object SubscriptionFilterMode {
    const val DISABLED = 0
    const val INCLUDE = 1
    const val EXCLUDE = 2
}

object Action {
    const val SERVICE = "io.nekohasekai.sagernet.SERVICE"
    const val CLOSE = "io.nekohasekai.sagernet.CLOSE"
    const val RELOAD = "io.nekohasekai.sagernet.RELOAD"

    // const val SWITCH_WAKE_LOCK = "io.nekohasekai.sagernet.SWITCH_WAKELOCK"
    const val RESET_UPSTREAM_CONNECTIONS = "moe.nb4a.RESET_UPSTREAM_CONNECTIONS"
}
