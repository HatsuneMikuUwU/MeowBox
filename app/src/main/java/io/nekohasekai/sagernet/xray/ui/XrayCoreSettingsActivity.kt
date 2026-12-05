package io.nekohasekai.sagernet.xray.ui

import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.PluginManagerActivity
import io.nekohasekai.sagernet.ui.ThemedActivity
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.xray.XrayConfigBuilder
import io.nekohasekai.sagernet.xray.XrayDataStore
import io.nekohasekai.sagernet.xray.XrayKeys
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreEditTextPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreListPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreSwitchPref
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore

class XrayCoreSettingsActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val store = rememberComposePreferenceStore(XrayDataStore.configurationStore)
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            val xraySniffing = store.getBoolean(XrayKeys.XRAY_SNIFFING_ENABLED, true)
            val xrayMux = store.getBoolean(XrayKeys.XRAY_MUX_ENABLED, false)
            val xrayMuxXudpConc = store.getString(XrayKeys.XRAY_MUX_XUDP_CONCURRENCY, "8").toIntOrNull() ?: 8
            val xrayFragment = store.getBoolean(XrayKeys.XRAY_FRAGMENT_ENABLED, false)
            val xrayHappyEyeballs = store.getBoolean(XrayKeys.XRAY_SOCKOPT_HAPPY_EYEBALLS, false)
            val xrayDnsDisableCache = store.getBoolean(XrayKeys.XRAY_DNS_DISABLE_CACHE, false)

            fun notifyNeedReload() {
                if (DataStore.serviceState.canStop) {
                    showComposeSnackbar(
                        message = context.getString(R.string.need_reload),
                        actionLabel = context.getString(R.string.apply),
                        onAction = { SagerNet.reloadService() },
                    )
                }
            }

            fun notifyXrayChanged() {
                if (!XrayConfigBuilder.isXrayPluginInstalled()) {
                    showComposeSnackbar(
                        message = context.getString(R.string.xray_plugin_not_installed_bulletin),
                        actionLabel = context.getString(R.string.plugin),
                        onAction = {
                            context.startActivity(Intent(context, PluginManagerActivity::class.java))
                        },
                    )
                } else if (!XrayConfigBuilder.isAnyProtocolUsingXray()) {
                    showComposeSnackbar(
                        message = context.getString(R.string.xray_plugin_not_applied_bulletin),
                    )
                } else {
                    notifyNeedReload()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenContainerColor()),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                    contentPadding = PaddingValues(
                        top = topSpace + 6.dp,
                        bottom = navBottom + 24.dp,
                    ),
                ) {
                    // 1. Core & Log
                    item(key = "sec_xray_core") {
                        PrefCategory(titleRes = R.string.xray_sec_core) {
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_LOG_LEVEL,
                                icon = Icons.Rounded.BugReport,
                                titleRes = R.string.xray_log_level,
                                entriesRes = R.array.xray_loglevel_entry,
                                defaultValue = "warning",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_DNS_LOG,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.xray_dns_log,
                                summaryRes = R.string.xray_dns_log_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_MASK_ADDRESS,
                                icon = Icons.Rounded.Security,
                                titleRes = R.string.xray_mask_address,
                                entriesRes = R.array.xray_mask_address_entry,
                                entryValuesRes = R.array.xray_mask_address_value,
                                defaultValue = "",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_ROUTING_DOMAIN_STRATEGY,
                                icon = Icons.Rounded.AltRoute,
                                titleRes = R.string.xray_routing_domain_strategy,
                                entriesRes = R.array.xray_routing_domain_strategy_entry,
                                defaultValue = "AsIs",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKS_UDP,
                                icon = Icons.Rounded.NetworkCheck,
                                titleRes = R.string.xray_socks_udp,
                                summaryRes = R.string.xray_socks_udp_summary,
                                defaultValue = true,
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                        }
                    }

                    // 2. Policy
                    item(key = "sec_xray_policy") {
                        PrefCategory(titleRes = R.string.xray_sec_policy) {
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_POLICY_HANDSHAKE,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_policy_handshake,
                                defaultValue = "4",
                                isNumber = true,
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_POLICY_CONN_IDLE,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_policy_conn_idle,
                                defaultValue = "300",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_POLICY_UPLINK_ONLY,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_policy_uplink_only,
                                defaultValue = "1",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_POLICY_DOWNLINK_ONLY,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_policy_downlink_only,
                                defaultValue = "1",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_POLICY_BUFFER_SIZE,
                                icon = Icons.Rounded.Memory,
                                titleRes = R.string.xray_policy_buffer_size,
                                defaultValue = "0",
                                isNumber = true,
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyXrayChanged() },
                            )
                        }
                    }

                    // 3. DNS
                    item(key = "sec_xray_dns") {
                        PrefCategory(titleRes = R.string.xray_sec_dns) {
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_FALLBACK_DNS,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.xray_fallback_dns,
                                defaultValue = "1.1.1.1,8.8.8.8",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_DNS_QUERY_STRATEGY,
                                icon = Icons.Rounded.AltRoute,
                                titleRes = R.string.xray_dns_query_strategy,
                                entriesRes = R.array.xray_dns_query_strategy_entry,
                                defaultValue = "UseIP",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_DNS_DISABLE_CACHE,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.xray_dns_disable_cache,
                                summaryRes = R.string.xray_dns_disable_cache_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            if (!xrayDnsDisableCache) {
                                StoreSwitchPref(
                                    store = store,
                                    key = XrayKeys.XRAY_DNS_SERVE_STALE,
                                    icon = Icons.Rounded.Dns,
                                    titleRes = R.string.xray_dns_serve_stale,
                                    summaryRes = R.string.xray_dns_serve_stale_summary,
                                    defaultValue = false,
                                    onChanged = {
                                        notifyXrayChanged()
                                        true
                                    },
                                )
                            }
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_DNS_ENABLE_PARALLEL_QUERY,
                                icon = Icons.Rounded.Bolt,
                                titleRes = R.string.xray_dns_parallel_query,
                                summaryRes = R.string.xray_dns_parallel_query_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_DNS_CLIENT_IP,
                                icon = Icons.Rounded.Domain,
                                titleRes = R.string.xray_dns_client_ip,
                                defaultValue = "",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_DNS_HOSTS,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.xray_dns_hosts,
                                defaultValue = "",
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyXrayChanged() },
                            )
                        }
                    }

                    // 4. Sniffing
                    item(key = "sec_xray_sniffing") {
                        PrefCategory(titleRes = R.string.xray_sec_sniffing) {
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_SNIFFING_ENABLED,
                                icon = Icons.Rounded.Domain,
                                titleRes = R.string.xray_sniffing_enable,
                                summaryRes = R.string.xray_sniffing_summary,
                                defaultValue = true,
                                position = if (xraySniffing) ExpressiveGroupPosition.TOP else ExpressiveGroupPosition.SINGLE,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            if (xraySniffing) {
                                StoreSwitchPref(
                                    store = store,
                                    key = XrayKeys.XRAY_ROUTE_ONLY_ENABLED,
                                    icon = Icons.Rounded.AltRoute,
                                    titleRes = R.string.xray_route_only,
                                    summaryRes = R.string.xray_route_only_summary,
                                    defaultValue = true,
                                    onChanged = {
                                        notifyXrayChanged()
                                        true
                                    },
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = XrayKeys.XRAY_SNIFFING_METADATA_ONLY,
                                    icon = Icons.Rounded.Domain,
                                    titleRes = R.string.xray_sniffing_metadata_only,
                                    summaryRes = R.string.xray_sniffing_metadata_only_summary,
                                    defaultValue = false,
                                    onChanged = {
                                        notifyXrayChanged()
                                        true
                                    },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_SNIFFING_DOMAINS_EXCLUDED,
                                    icon = Icons.Rounded.Domain,
                                    titleRes = R.string.xray_sniffing_domains_excluded,
                                    defaultValue = "",
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyXrayChanged() },
                                )
                            }
                        }
                    }

                    // 5. Mux (XUDP / QUIC)
                    item(key = "sec_xray_mux") {
                        PrefCategory(titleRes = R.string.xray_sec_mux) {
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_MUX_ENABLED,
                                icon = Icons.Rounded.Layers,
                                titleRes = R.string.xray_mux_enable,
                                summaryRes = R.string.xray_mux_summary,
                                defaultValue = false,
                                position = if (xrayMux) ExpressiveGroupPosition.TOP else ExpressiveGroupPosition.SINGLE,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            if (xrayMux) {
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_MUX_CONCURRENCY,
                                    icon = Icons.Rounded.Layers,
                                    titleRes = R.string.xray_mux_concurrency,
                                    defaultValue = "8",
                                    isNumber = true,
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_MUX_XUDP_CONCURRENCY,
                                    icon = Icons.Rounded.Layers,
                                    titleRes = R.string.xray_mux_xudp_concurrency,
                                    defaultValue = "8",
                                    isNumber = true,
                                    position = if (xrayMuxXudpConc >= 0) ExpressiveGroupPosition.MIDDLE else ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyXrayChanged() },
                                )
                                if (xrayMuxXudpConc >= 0) {
                                    StoreListPref(
                                        store = store,
                                        key = XrayKeys.XRAY_MUX_XUDP_QUIC,
                                        icon = Icons.Rounded.Layers,
                                        titleRes = R.string.xray_mux_xudp_quic,
                                        entriesRes = R.array.xray_mux_xudp_quic_entry,
                                        entryValuesRes = R.array.xray_mux_xudp_quic_value,
                                        defaultValue = "skip",
                                        position = ExpressiveGroupPosition.BOTTOM,
                                        onChanged = { notifyXrayChanged() },
                                    )
                                }
                            }
                        }
                    }

                    // 6. Fragment & Noise (finalmask)
                    item(key = "sec_xray_fragment") {
                        PrefCategory(titleRes = R.string.xray_sec_fragment) {
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_FRAGMENT_ENABLED,
                                icon = Icons.Rounded.Build,
                                titleRes = R.string.xray_fragment_enable,
                                summaryRes = R.string.xray_fragment_summary,
                                defaultValue = false,
                                position = if (xrayFragment) ExpressiveGroupPosition.TOP else ExpressiveGroupPosition.SINGLE,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            if (xrayFragment) {
                                StoreListPref(
                                    store = store,
                                    key = XrayKeys.XRAY_FRAGMENT_PACKETS,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_packets,
                                    entriesRes = R.array.xray_fragment_packets_entry,
                                    defaultValue = "tlshello",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_FRAGMENT_LENGTH,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_length,
                                    defaultValue = "50-100",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_FRAGMENT_INTERVAL,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_interval,
                                    defaultValue = "10-20",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_FRAGMENT_MAXSPLIT,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_maxsplit,
                                    defaultValue = "10",
                                    isNumber = true,
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_NOISE_RAND,
                                    icon = Icons.Rounded.Tune,
                                    titleRes = R.string.xray_noise_rand,
                                    defaultValue = "10-20",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_NOISE_DELAY,
                                    icon = Icons.Rounded.Timer,
                                    titleRes = R.string.xray_noise_delay,
                                    defaultValue = "10-16",
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyXrayChanged() },
                                )
                            }
                        }
                    }

                    // 7. Transport & TLS
                    item(key = "sec_xray_transport") {
                        PrefCategory(titleRes = R.string.xray_sec_transport) {
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_TLS_SESSION_RESUMPTION,
                                icon = Icons.Rounded.Security,
                                titleRes = R.string.xray_tls_session_resumption,
                                summaryRes = R.string.xray_tls_session_resumption_summary,
                                defaultValue = false,
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_TLS_MIN_VERSION,
                                icon = Icons.Rounded.Security,
                                titleRes = R.string.xray_tls_min_version,
                                entriesRes = R.array.xray_tls_version_entry,
                                entryValuesRes = R.array.xray_tls_version_value,
                                defaultValue = "",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_TLS_MAX_VERSION,
                                icon = Icons.Rounded.Security,
                                titleRes = R.string.xray_tls_max_version,
                                entriesRes = R.array.xray_tls_version_entry,
                                entryValuesRes = R.array.xray_tls_version_value,
                                defaultValue = "",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_TLS_USE_SYSTEM_CA,
                                icon = Icons.Rounded.Security,
                                titleRes = R.string.xray_tls_use_system_ca,
                                summaryRes = R.string.xray_tls_use_system_ca_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_TLS_DISABLE_SYSTEM_ROOT,
                                icon = Icons.Rounded.Security,
                                titleRes = R.string.xray_tls_disable_system_root,
                                summaryRes = R.string.xray_tls_disable_system_root_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_WS_HEARTBEAT,
                                icon = Icons.Rounded.Bolt,
                                titleRes = R.string.xray_ws_heartbeat,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_HYSTERIA_PORT_HOPPING_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_hysteria_port_hopping_interval,
                                defaultValue = "30",
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyXrayChanged() },
                            )
                        }
                    }

                    // 8. Socket Options (sockopt)
                    item(key = "sec_xray_sockopt") {
                        PrefCategory(titleRes = R.string.xray_sec_sockopt) {
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_DOMAIN_STRATEGY,
                                icon = Icons.Rounded.AltRoute,
                                titleRes = R.string.xray_sockopt_domain_strategy,
                                entriesRes = R.array.xray_sockopt_domain_strategy_entry,
                                entryValuesRes = R.array.xray_sockopt_domain_strategy_value,
                                defaultValue = "",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_TFO,
                                icon = Icons.Rounded.Bolt,
                                titleRes = R.string.xray_sockopt_tfo,
                                summaryRes = R.string.xray_sockopt_tfo_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_MPTCP,
                                icon = Icons.Rounded.NetworkCheck,
                                titleRes = R.string.xray_sockopt_mptcp,
                                summaryRes = R.string.xray_sockopt_mptcp_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            StoreListPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_CONGESTION,
                                icon = Icons.Rounded.Speed,
                                titleRes = R.string.xray_sockopt_congestion,
                                entriesRes = R.array.xray_tcp_congestion_entry,
                                entryValuesRes = R.array.xray_tcp_congestion_value,
                                defaultValue = "",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_TCP_KEEP_ALIVE_IDLE,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_tcp_keep_alive_idle,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_TCP_KEEP_ALIVE_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_tcp_keep_alive_interval,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_TCP_USER_TIMEOUT,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_sockopt_tcp_user_timeout,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_TCP_MAX_SEG,
                                icon = Icons.Rounded.Tune,
                                titleRes = R.string.xray_sockopt_tcp_max_seg,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_TCP_WINDOW_CLAMP,
                                icon = Icons.Rounded.Tune,
                                titleRes = R.string.xray_sockopt_tcp_window_clamp,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = XrayKeys.XRAY_SOCKOPT_HAPPY_EYEBALLS,
                                icon = Icons.Rounded.Speed,
                                titleRes = R.string.xray_sockopt_happy_eyeballs,
                                summaryRes = R.string.xray_sockopt_happy_eyeballs_summary,
                                defaultValue = false,
                                position = if (xrayHappyEyeballs) ExpressiveGroupPosition.MIDDLE else ExpressiveGroupPosition.BOTTOM,
                                onChanged = {
                                    notifyXrayChanged()
                                    true
                                },
                            )
                            if (xrayHappyEyeballs) {
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_SOCKOPT_HE_TRY_DELAY,
                                    icon = Icons.Rounded.Timer,
                                    titleRes = R.string.xray_sockopt_he_try_delay,
                                    defaultValue = "0",
                                    isNumber = true,
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = XrayKeys.XRAY_SOCKOPT_HE_PRIORITIZE_IPV6,
                                    icon = Icons.Rounded.AltRoute,
                                    titleRes = R.string.xray_sockopt_he_prioritize_ipv6,
                                    summaryRes = R.string.xray_sockopt_he_prioritize_ipv6_summary,
                                    defaultValue = false,
                                    onChanged = {
                                        notifyXrayChanged()
                                        true
                                    },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_SOCKOPT_HE_INTERLEAVE,
                                    icon = Icons.Rounded.Tune,
                                    titleRes = R.string.xray_sockopt_he_interleave,
                                    defaultValue = "1",
                                    isNumber = true,
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = XrayKeys.XRAY_SOCKOPT_HE_MAX_CONCURRENT,
                                    icon = Icons.Rounded.Tune,
                                    titleRes = R.string.xray_sockopt_he_max_concurrent,
                                    defaultValue = "4",
                                    isNumber = true,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyXrayChanged() },
                                )
                            }
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.xray_core_settings),
                    onBack = ::finish,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                FloatingBulletinHost(
                    hostState = composeSnackbarHostState,
                    backdrop = backdrop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}
