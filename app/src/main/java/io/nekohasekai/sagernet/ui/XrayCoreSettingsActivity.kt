package io.nekohasekai.sagernet.ui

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
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.xray.XrayConfigBuilder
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
            val store = rememberComposePreferenceStore(DataStore.configurationStore)
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            val xraySniffing = store.getBoolean(Key.XRAY_SNIFFING_ENABLED, true)
            val xrayMux = store.getBoolean(Key.XRAY_MUX_ENABLED, false)
            val xrayMuxXudpConc = store.getString(Key.XRAY_MUX_XUDP_CONCURRENCY, "8").toIntOrNull() ?: 8
            val xrayFragment = store.getBoolean(Key.XRAY_FRAGMENT_ENABLED, false)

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
                    // 1. Core, Log & Policy
                    item(key = "sec_xray_core") {
                        PrefCategory(titleRes = R.string.xray_sec_core) {
                            StoreListPref(
                                store = store,
                                key = Key.XRAY_LOG_LEVEL,
                                icon = Icons.Rounded.BugReport,
                                titleRes = R.string.xray_log_level,
                                entriesRes = R.array.xray_loglevel_entry,
                                defaultValue = "warning",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_FALLBACK_DNS,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.xray_fallback_dns,
                                defaultValue = "1.1.1.1,8.8.8.8",
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_POLICY_HANDSHAKE,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_policy_handshake,
                                defaultValue = "4",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_POLICY_CONN_IDLE,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_policy_conn_idle,
                                defaultValue = "300",
                                isNumber = true,
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyXrayChanged() },
                            )
                        }
                    }

                    // 2. Sniffing
                    item(key = "sec_xray_sniffing") {
                        PrefCategory(titleRes = R.string.xray_sec_sniffing) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.XRAY_SNIFFING_ENABLED,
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
                                    key = Key.XRAY_ROUTE_ONLY_ENABLED,
                                    icon = Icons.Rounded.AltRoute,
                                    titleRes = R.string.xray_route_only,
                                    summaryRes = R.string.xray_route_only_summary,
                                    defaultValue = true,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = {
                                        notifyXrayChanged()
                                        true
                                    },
                                )
                            }
                        }
                    }

                    // 3. Mux (XUDP / QUIC)
                    item(key = "sec_xray_mux") {
                        PrefCategory(titleRes = R.string.xray_sec_mux) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.XRAY_MUX_ENABLED,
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
                                    key = Key.XRAY_MUX_CONCURRENCY,
                                    icon = Icons.Rounded.Layers,
                                    titleRes = R.string.xray_mux_concurrency,
                                    defaultValue = "8",
                                    isNumber = true,
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_MUX_XUDP_CONCURRENCY,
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
                                        key = Key.XRAY_MUX_XUDP_QUIC,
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

                    // 4. Fragment & Noise (finalmask)
                    item(key = "sec_xray_fragment") {
                        PrefCategory(titleRes = R.string.xray_sec_fragment) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.XRAY_FRAGMENT_ENABLED,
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
                                    key = Key.XRAY_FRAGMENT_PACKETS,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_packets,
                                    entriesRes = R.array.xray_fragment_packets_entry,
                                    defaultValue = "tlshello",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_FRAGMENT_LENGTH,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_length,
                                    defaultValue = "50-100",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_FRAGMENT_INTERVAL,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_interval,
                                    defaultValue = "10-20",
                                    onChanged = { notifyXrayChanged() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_FRAGMENT_MAXSPLIT,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_maxsplit,
                                    defaultValue = "10",
                                    isNumber = true,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyXrayChanged() },
                                )
                            }
                        }
                    }

                    // 5. Transport & TLS
                    item(key = "sec_xray_transport") {
                        PrefCategory(titleRes = R.string.xray_sec_transport) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.XRAY_TLS_SESSION_RESUMPTION,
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
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_WS_HEARTBEAT,
                                icon = Icons.Rounded.Bolt,
                                titleRes = R.string.xray_ws_heartbeat,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_TCP_KEEP_ALIVE_IDLE,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_tcp_keep_alive_idle,
                                defaultValue = "0",
                                isNumber = true,
                                onChanged = { notifyXrayChanged() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_TCP_KEEP_ALIVE_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.xray_tcp_keep_alive_interval,
                                defaultValue = "0",
                                isNumber = true,
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyXrayChanged() },
                            )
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
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}
