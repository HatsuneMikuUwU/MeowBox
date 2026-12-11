package io.nekohasekai.sagernet.mihomo.ui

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
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Speed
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
import io.nekohasekai.sagernet.mihomo.MihomoConfigBuilder
import io.nekohasekai.sagernet.ui.PluginManagerActivity
import io.nekohasekai.sagernet.ui.ThemedActivity
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.BlurBackdropContainer
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreEditTextPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreListPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreSwitchPref
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore

class MihomoSettingsActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val store = rememberComposePreferenceStore(DataStore.configurationStore)
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            val disableKeepAlive = store.getBoolean(Key.MIHOMO_DISABLE_KEEP_ALIVE, false)
            val snifferEnabled = store.getBoolean(Key.MIHOMO_SNIFFER_ENABLED, false)
            val muxEnabled = store.getBoolean(Key.MIHOMO_MUX_ENABLED, false)

            fun notifyNeedReload() {
                if (DataStore.serviceState.canStop) {
                    showComposeSnackbar(
                        message = context.getString(R.string.need_reload),
                        actionLabel = context.getString(R.string.apply),
                        onAction = { SagerNet.reloadService() },
                    )
                }
            }

            fun notifyMihomoChanged() {
                if (!MihomoConfigBuilder.isMihomoPluginInstalled()) {
                    showComposeSnackbar(
                        message = context.getString(R.string.mihomo_plugin_not_installed_bulletin),
                        actionLabel = context.getString(R.string.plugin),
                        onAction = {
                            context.startActivity(Intent(context, PluginManagerActivity::class.java))
                        },
                    )
                } else if (!MihomoConfigBuilder.isAnyProtocolUsingMihomo()) {
                    showComposeSnackbar(
                        message = context.getString(R.string.mihomo_plugin_not_applied_bulletin),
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
                BlurBackdropContainer(backdrop = backdrop) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = topSpace + 6.dp,
                            bottom = navBottom + 24.dp,
                        ),
                    ) {
                        // 1. Core
                        item(key = "sec_mihomo_core") {
                            PrefCategory(titleRes = R.string.mihomo_sec_core) {
                                StoreListPref(
                                    store = store,
                                    key = Key.MIHOMO_LOG_LEVEL,
                                    icon = Icons.Rounded.BugReport,
                                    titleRes = R.string.mihomo_log_level,
                                    entriesRes = R.array.mihomo_loglevel_entry,
                                    defaultValue = "warning",
                                    position = ExpressiveGroupPosition.TOP,
                                    onChanged = { notifyMihomoChanged() },
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_TCP_CONCURRENT,
                                    icon = Icons.Rounded.Speed,
                                    titleRes = R.string.mihomo_tcp_concurrent,
                                    summaryRes = R.string.mihomo_tcp_concurrent_summary,
                                    defaultValue = true,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_UNIFIED_DELAY,
                                    icon = Icons.Rounded.Timer,
                                    titleRes = R.string.mihomo_unified_delay,
                                    summaryRes = R.string.mihomo_unified_delay_summary,
                                    defaultValue = true,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                                StoreListPref(
                                    store = store,
                                    key = Key.MIHOMO_GLOBAL_CLIENT_FINGERPRINT,
                                    icon = Icons.Rounded.Fingerprint,
                                    titleRes = R.string.mihomo_global_fingerprint,
                                    entriesRes = R.array.mihomo_fingerprint_entry,
                                    entryValuesRes = R.array.mihomo_fingerprint_value,
                                    defaultValue = "",
                                    onChanged = { notifyMihomoChanged() },
                                )
                                StoreListPref(
                                    store = store,
                                    key = Key.MIHOMO_FIND_PROCESS_MODE,
                                    icon = Icons.AutoMirrored.Rounded.AltRoute,
                                    titleRes = R.string.mihomo_find_process_mode,
                                    entriesRes = R.array.mihomo_find_process_mode_entry,
                                    defaultValue = "off",
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyMihomoChanged() },
                                )
                            }
                        }
    
                        // 2. Connection & Keep-Alive
                        item(key = "sec_mihomo_connection") {
                            PrefCategory(titleRes = R.string.mihomo_sec_connection) {
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_DISABLE_KEEP_ALIVE,
                                    icon = Icons.Rounded.NetworkCheck,
                                    titleRes = R.string.mihomo_disable_keep_alive,
                                    defaultValue = false,
                                    position = ExpressiveGroupPosition.TOP,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                                if (!disableKeepAlive) {
                                    StoreEditTextPref(
                                        store = store,
                                        key = Key.MIHOMO_KEEP_ALIVE_IDLE,
                                        icon = Icons.Rounded.Timer,
                                        titleRes = R.string.mihomo_keep_alive_idle,
                                        defaultValue = "15",
                                        isNumber = true,
                                        onChanged = { notifyMihomoChanged() },
                                    )
                                    StoreEditTextPref(
                                        store = store,
                                        key = Key.MIHOMO_KEEP_ALIVE_INTERVAL,
                                        icon = Icons.Rounded.Timer,
                                        titleRes = R.string.mihomo_keep_alive_interval,
                                        defaultValue = "15",
                                        isNumber = true,
                                        onChanged = { notifyMihomoChanged() },
                                    )
                                }
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_INBOUND_TFO,
                                    icon = Icons.Rounded.Speed,
                                    titleRes = R.string.mihomo_inbound_tfo,
                                    defaultValue = false,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_INBOUND_MPTCP,
                                    icon = Icons.Rounded.NetworkCheck,
                                    titleRes = R.string.mihomo_inbound_mptcp,
                                    defaultValue = false,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                            }
                        }
    
                        // 3. Sniffer
                        item(key = "sec_mihomo_sniffer") {
                            PrefCategory(titleRes = R.string.mihomo_sec_sniffer) {
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_SNIFFER_ENABLED,
                                    icon = Icons.Rounded.Domain,
                                    titleRes = R.string.mihomo_sniffer_enable,
                                    summaryRes = R.string.mihomo_sniffer_summary,
                                    defaultValue = false,
                                    position = if (snifferEnabled) ExpressiveGroupPosition.TOP else ExpressiveGroupPosition.SINGLE,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                                if (snifferEnabled) {
                                    StoreSwitchPref(
                                        store = store,
                                        key = Key.MIHOMO_SNIFFER_OVERRIDE_DEST,
                                        icon = Icons.AutoMirrored.Rounded.AltRoute,
                                        titleRes = R.string.mihomo_sniffer_override_dest,
                                        defaultValue = true,
                                        position = ExpressiveGroupPosition.BOTTOM,
                                        onChanged = {
                                            notifyMihomoChanged()
                                            true
                                        },
                                    )
                                }
                            }
                        }
    
                        // 4. Sing-Mux
                        item(key = "sec_mihomo_mux") {
                            PrefCategory(titleRes = R.string.mihomo_sec_mux) {
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.MIHOMO_MUX_ENABLED,
                                    icon = Icons.Rounded.Layers,
                                    titleRes = R.string.mihomo_mux_enable,
                                    summaryRes = R.string.mihomo_mux_summary,
                                    defaultValue = false,
                                    position = if (muxEnabled) ExpressiveGroupPosition.TOP else ExpressiveGroupPosition.SINGLE,
                                    onChanged = {
                                        notifyMihomoChanged()
                                        true
                                    },
                                )
                                if (muxEnabled) {
                                    StoreListPref(
                                        store = store,
                                        key = Key.MIHOMO_MUX_PROTOCOL,
                                        icon = Icons.Rounded.Layers,
                                        titleRes = R.string.mihomo_mux_protocol,
                                        entriesRes = R.array.mihomo_mux_protocol_entry,
                                        defaultValue = "h2mux",
                                        onChanged = { notifyMihomoChanged() },
                                    )
                                    StoreEditTextPref(
                                        store = store,
                                        key = Key.MIHOMO_MUX_MAX_CONNECTIONS,
                                        icon = Icons.Rounded.Layers,
                                        titleRes = R.string.mihomo_mux_max_connections,
                                        defaultValue = "4",
                                        isNumber = true,
                                        onChanged = { notifyMihomoChanged() },
                                    )
                                    StoreSwitchPref(
                                        store = store,
                                        key = Key.MIHOMO_MUX_PADDING,
                                        icon = Icons.Rounded.Layers,
                                        titleRes = R.string.mihomo_mux_padding,
                                        defaultValue = false,
                                        position = ExpressiveGroupPosition.BOTTOM,
                                        onChanged = {
                                            notifyMihomoChanged()
                                            true
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.mihomo_settings),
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
