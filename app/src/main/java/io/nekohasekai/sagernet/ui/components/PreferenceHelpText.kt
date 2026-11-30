package io.nekohasekai.sagernet.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R

@StringRes
fun resolvePreferenceHelpRes(key: String): Int? = when (key) {
    Key.PROFILE_NAME, "name" -> R.string.pref_help_profile_name
    Key.GROUP_NAME -> R.string.pref_help_group_name
    "groupOutboundDns" -> R.string.pref_help_group_outbound_dns
    Key.SUBSCRIPTION_LINK -> R.string.pref_help_subscription_link
    Key.SUBSCRIPTION_SERVER_DNS -> R.string.pref_help_subscription_server_dns
    Key.SUBSCRIPTION_FILTER_REGEX -> R.string.pref_help_subscription_filter_regex
    Key.SUBSCRIPTION_AUTO_UPDATE_DELAY -> R.string.pref_help_subscription_auto_update_delay
    Key.SUBSCRIPTION_USER_AGENT -> R.string.pref_help_subscription_user_agent
    Key.SUBSCRIPTION_HWID -> R.string.pref_help_subscription_hwid
    "proxySetGroupFilter" -> R.string.pref_help_proxy_set_group_filter
    "proxySetTestUrl" -> R.string.pref_help_proxy_set_test_url
    "proxySetInterval" -> R.string.pref_help_proxy_set_interval
    "proxySetIdleTimeout" -> R.string.pref_help_proxy_set_idle_timeout
    "proxySetTolerance" -> R.string.pref_help_proxy_set_tolerance
    Key.ROUTE_NAME -> R.string.pref_help_route_name
    Key.ROUTE_DOMAIN -> R.string.pref_help_route_domain
    Key.ROUTE_IP -> R.string.pref_help_route_ip
    Key.ROUTE_PORT -> R.string.pref_help_route_port
    Key.ROUTE_SOURCE -> R.string.pref_help_route_source
    Key.ROUTE_SOURCE_PORT -> R.string.pref_help_route_source_port
    Key.ROUTE_PROTOCOL -> R.string.pref_help_route_protocol
    Key.ROUTE_RULESET -> R.string.pref_help_route_ruleset
    "routeSsid" -> R.string.pref_help_route_ssid
    "routeBssid" -> R.string.pref_help_route_bssid
    "routeClashMode" -> R.string.pref_help_route_clash_mode
    "routeClientType" -> R.string.pref_help_route_client_type
    "routeNetworkType" -> R.string.pref_help_route_network_type
    "routeNetworkInterfaceAddress" -> R.string.pref_help_route_network_interface_address
    "routePackageNameRegex" -> R.string.pref_help_route_package_regex
    "routeOverrideAddress" -> R.string.pref_help_route_override_address
    "routeOverridePort" -> R.string.pref_help_route_override_port
    "routeResolveClientSubnet" -> R.string.pref_help_route_resolve_client_subnet
    "routeResolveRewriteTTL" -> R.string.pref_help_route_resolve_rewrite_ttl
    "routeSniffTimeout" -> R.string.pref_help_route_sniff_timeout
    "routeSniffers" -> R.string.pref_help_route_sniffers
    "routeTlsFragmentFallbackDelay", "tlsFragmentFallbackDelay" -> R.string.pref_help_tls_fragment_fallback_delay
    "routeTlsSpoof", "tlsSpoof" -> R.string.pref_help_tls_spoof
    "routeTlsSpoofMethod", "tlsSpoofMethod" -> R.string.pref_help_tls_spoof_method
    Key.REMOTE_DNS -> R.string.pref_help_remote_dns
    Key.DIRECT_DNS -> R.string.pref_help_direct_dns
    Key.BOOTSTRAP_DNS -> R.string.pref_help_bootstrap_dns
    Key.DNS_HOSTS -> R.string.pref_help_dns_hosts
    Key.DNS_CACHE_CAPACITY -> R.string.pref_help_dns_cache_capacity
    Key.DNS_OPTIMISTIC_CACHE -> R.string.pref_help_dns_optimistic_cache
    Key.DNS_QUERY_TIMEOUT -> R.string.pref_help_dns_query_timeout
    Key.LOCAL_DNS_PORT -> R.string.pref_help_local_dns_port
    Key.FAKE_DNS_RANGE_4 -> R.string.pref_help_fake_dns_range_4
    Key.FAKE_DNS_RANGE_6 -> R.string.pref_help_fake_dns_range_6
    Key.VPN_SESSION_NAME -> R.string.pref_help_vpn_session_name
    Key.HTTP_PROXY_BYPASS -> R.string.pref_help_http_proxy_bypass
    Key.DEBUG_LISTEN -> R.string.pref_help_debug_listen
    Key.LOG_MAX_LINE -> R.string.pref_help_log_max_line
    Key.IP_TEST_SERVERS -> R.string.pref_help_ip_test_servers
    Key.MDNS_INTERFACES -> R.string.pref_help_mdns_interfaces
    Key.NETWORK_PREFERRED_INTERFACES -> R.string.pref_help_network_preferred_interfaces
    Key.NTP_ADDRESS -> R.string.pref_help_ntp_address
    Key.NTP_PORT -> R.string.pref_help_ntp_port
    Key.NTP_INTERVAL -> R.string.pref_help_ntp_interval
    Key.RULES_GEOIP_URL -> R.string.pref_help_rules_geoip_url
    Key.RULES_GEOSITE_URL -> R.string.pref_help_rules_geosite_url
    Key.RULES_UPDATE_INTERVAL -> R.string.pref_help_rules_update_interval
    Key.TCP_KEEP_ALIVE_IDLE -> R.string.pref_help_tcp_keep_alive_idle
    Key.TCP_KEEP_ALIVE_INTERVAL -> R.string.pref_help_tcp_keep_alive_interval
    Key.UDP_TIMEOUT -> R.string.pref_help_udp_timeout
    Key.UPLOAD_SPEED, Key.DEFAULT_UPLOAD_SPEED, Key.SERVER_UPLOAD_SPEED -> R.string.pref_help_upload_speed
    Key.DOWNLOAD_SPEED, Key.DEFAULT_DOWNLOAD_SPEED, Key.SERVER_DOWNLOAD_SPEED -> R.string.pref_help_download_speed
    Key.WEBDAV_SERVER -> R.string.pref_help_webdav_server
    Key.WEBDAV_PATH -> R.string.pref_help_webdav_path
    Key.WEBDAV_USERNAME -> R.string.pref_help_webdav_username
    Key.WEBDAV_PASSWORD -> R.string.pref_help_webdav_password
    Key.SERVER_ADDRESS, "server" -> R.string.pref_help_server_address
    Key.SERVER_PORT -> R.string.pref_help_server_port
    "serverPorts" -> R.string.pref_help_server_ports
    "username", Key.SERVER_USERNAME -> R.string.pref_help_username
    "password", Key.SERVER_PASSWORD, Key.SERVER_PASSWORD1, "auth" -> R.string.pref_help_password
    "uuid", Key.SERVER_USER_ID -> R.string.pref_help_uuid
    "alterId" -> R.string.pref_help_alter_id
    "vlessEncryption" -> R.string.pref_help_vless_encryption
    "sni", Key.SERVER_SNI, "tlsServerName", "serverName" -> R.string.pref_help_sni
    "alpn", Key.SERVER_ALPN -> R.string.pref_help_alpn
    "host", Key.SERVER_HOST, "obfsHost" -> R.string.pref_help_host
    "path", Key.SERVER_PATH -> R.string.pref_help_path
    "headers", Key.SERVER_HEADERS -> R.string.pref_help_headers
    "certificate", "certificates", Key.SERVER_CERTIFICATES, "certificateAuthority" -> R.string.pref_help_certificates
    "certificateSha256", "certPublicKeySha256", Key.SERVER_PINNED_CERT_CHAIN_SHA256, "peerFingerprint", "tlsPeerFingerprint" -> R.string.pref_help_cert_sha256
    "clientCert", "clientCertificate", "mcaCertificate" -> R.string.pref_help_client_cert
    "clientKey", "mcaKey" -> R.string.pref_help_client_key
    "clientKeyPassword", "mcaKeyPassword" -> R.string.pref_help_client_key_password
    "echConfig" -> R.string.pref_help_ech_config
    "echQueryServerName" -> R.string.pref_help_ech_query_server_name
    "realityPubKey" -> R.string.pref_help_reality_pub_key
    "realityShortId" -> R.string.pref_help_reality_short_id
    "wsMaxEarlyData" -> R.string.pref_help_ws_max_early_data
    "earlyDataHeaderName" -> R.string.pref_help_early_data_header_name
    "xhttpExtra" -> R.string.pref_help_xhttp_extra
    "mKcpSeed" -> R.string.pref_help_mkcp_seed
    "kcpMtu" -> R.string.pref_help_kcp_mtu
    "kcpTti" -> R.string.pref_help_kcp_tti
    Key.SERVER_OBFS, Key.SERVER_OBFS_PARAM, Key.SERVER_PROTOCOL_PARAM, "pluginConfig" -> R.string.pref_help_obfs
    Key.MTU, Key.SERVER_MTU, "initialMTU", "minimumMTU" -> R.string.pref_help_mtu
    "muxConcurrency", "maxConcurrentStreams", Key.SERVER_INSECURE_CONCURRENCY -> R.string.pref_help_mux_concurrency
    "muxMaxConnections" -> R.string.pref_help_mux_max_connections
    "muxMinStreams" -> R.string.pref_help_mux_min_streams
    "muxBrutalUpMbps" -> R.string.pref_help_mux_brutal_up
    "muxBrutalDownMbps" -> R.string.pref_help_mux_brutal_down
    Key.SERVER_HOP_INTERVAL, "hopIntervalMax", "hopIntervalJitter" -> R.string.pref_help_hop_interval
    "streamReceiveWindow", "connectionReceiveWindow", Key.SERVER_STREAM_RECEIVE_WINDOW, Key.SERVER_CONNECTION_RECEIVE_WINDOW -> R.string.pref_help_receive_window
    "congestionControl", "quicCongestionControl", "bbrProfile" -> R.string.pref_help_congestion_control
    "idleSessionCheckInterval", "idleSessionTimeout", "idleTimeout", "tunnelTimeout" -> R.string.pref_help_idle_session
    "minIdleSession" -> R.string.pref_help_min_idle_session
    "keepAliveInterval", "keepAlivePeriod", "persistentKeepaliveInterval", "peerPersistentKeepalive" -> R.string.pref_help_keepalive
    "clientMetadata" -> R.string.pref_help_client_metadata
    "initialPacketSize" -> R.string.pref_help_initial_packet_size
    "maxPaths" -> R.string.pref_help_max_paths
    "extraPaths" -> R.string.pref_help_extra_paths
    "localAddress" -> R.string.pref_help_local_address
    "privateKey", Key.SERVER_PRIVATE_KEY -> R.string.pref_help_private_key
    "peerPublicKey", "serverPublicKey" -> R.string.pref_help_public_key
    "peerPreSharedKey", "preSharedKey", "psk" -> R.string.pref_help_psk
    "reserved" -> R.string.pref_help_reserved
    "listenPort" -> R.string.pref_help_listen_port
    "jc" -> R.string.pref_help_awg_jc
    "jmin" -> R.string.pref_help_awg_jmin
    "jmax" -> R.string.pref_help_awg_jmax
    "s1" -> R.string.pref_help_awg_s1
    "s2" -> R.string.pref_help_awg_s2
    "s3" -> R.string.pref_help_awg_s3
    "s4" -> R.string.pref_help_awg_s4
    "h1", "h2", "h3", "h4" -> R.string.pref_help_awg_h
    "i1", "i2", "i3", "i4", "i5" -> R.string.pref_help_awg_i
    "headerProtectionKey" -> R.string.pref_help_awg_header_protection_key
    "contentPaddingAddition" -> R.string.pref_help_awg_content_padding
    "rekeyAfterTime", "rekeyTimeout", "rejectAfterTime", "keepaliveTimeout", "maxHandshakeAttempts" -> R.string.pref_help_awg_timing
    "domains" -> R.string.pref_help_mdns_domains
    "encryptionKey" -> R.string.pref_help_mdns_encryption_key
    "resolvers" -> R.string.pref_help_mdns_resolvers
    "localDNSCacheMaxRecords", "localDNSCacheTTLSeconds", "localDNSPendingTimeoutSeconds", "dnsResponseFragmentTimeoutSeconds", "localDNSCacheFlushIntervalSeconds" -> R.string.pref_help_mdns_dns_cache
    "packetDuplicationCount", "setupPacketDuplicationCount", "streamResolverFailoverResendThreshold", "streamResolverFailoverCooldown", "autoDisableTimeoutWindowSeconds" -> R.string.pref_help_mdns_health
    "compressionMinSize" -> R.string.pref_help_mdns_compression
    "minUploadMTU", "minDownloadMTU", "maxUploadMTU", "maxDownloadMTU", "mtuTestRetries", "mtuTestTimeout", "mtuTestParallelism" -> R.string.pref_help_mdns_mtu
    "rxTxWorkers", "tunnelProcessWorkers", "tunnelPacketTimeoutSeconds", "dispatcherIdlePollIntervalSeconds", "rxChannelSize", "socksUDPAssociateReadTimeoutSeconds", "clientTerminalStreamRetentionSeconds", "clientCancelledSetupRetentionSeconds" -> R.string.pref_help_mdns_runtime
    "sessionInitRetryBaseSeconds", "sessionInitRetryStepSeconds", "sessionInitRetryLinearAfter", "sessionInitRetryMaxSeconds", "sessionInitBusyRetryIntervalSeconds", "sessionInitRacingCount", "pingAggressiveIntervalSeconds", "pingLazyIntervalSeconds", "pingCooldownIntervalSeconds", "pingColdIntervalSeconds", "pingWarmThresholdSeconds", "pingCoolThresholdSeconds", "pingColdThresholdSeconds" -> R.string.pref_help_mdns_session_ping
    "maxPacketsPerBatch", "arqWindowSize", "arqInitialRTOSeconds", "arqMaxRTOSeconds", "arqControlInitialRTOSeconds", "arqControlMaxRTOSeconds", "arqMaxControlRetries", "arqInactivityTimeoutSeconds", "arqDataPacketTTLSeconds", "arqControlPacketTTLSeconds", "arqMaxDataRetries", "arqDataNackMaxGap", "arqDataNackInitialDelaySeconds", "arqDataNackRepeatSeconds", "arqTerminalDrainTimeoutSeconds", "arqTerminalAckWaitTimeoutSeconds" -> R.string.pref_help_mdns_arq
    "cliStrategy" -> R.string.pref_help_byedpi_cli
    "authKey" -> R.string.pref_help_tailscale_auth_key
    "controlURL" -> R.string.pref_help_tailscale_control_url
    "hostname", "localHostname" -> R.string.pref_help_tailscale_hostname
    "stateDirectory", "taildropDirectory" -> R.string.pref_help_tailscale_state_dir
    "exitNode" -> R.string.pref_help_tailscale_exit_node
    "advertiseRoutes" -> R.string.pref_help_tailscale_routes
    "advertiseTags" -> R.string.pref_help_tailscale_tags
    "derpMapURL", "derpRegion", "derpServers", "serverDiscoKey" -> R.string.pref_help_tailscale_derp
    "cipher", "dataCiphers", "compression" -> R.string.pref_help_openvpn_cipher
    "controlWrapType", "controlWrapKey", "controlWrapDirection" -> R.string.pref_help_openvpn_tls_crypt
    "remoteCertificateKU", "remoteCertificateEKU" -> R.string.pref_help_openvpn_cert_ku
    "authGroup", "flavor", "reportedOS", "userAgent", "serverNameType", "httpVersion", "network", "trafficPattern", "userKey" -> R.string.pref_help_openconnect_auth_group
    "commandArgs", "configFileName", "environment" -> R.string.pref_help_custom_plugin
    else -> null
}

@Composable
fun resolvePreferenceHelpText(key: String): String? =
    resolvePreferenceHelpRes(key)?.let { stringResource(it) }
