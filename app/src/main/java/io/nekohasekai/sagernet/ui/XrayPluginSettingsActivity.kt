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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Layers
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

class XrayPluginSettingsActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val store = rememberComposePreferenceStore(DataStore.configurationStore)
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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

            fun notifyXrayProviderSelected(selectedValue: String, xrayValue: String = "1") {
                if (selectedValue == xrayValue && !XrayConfigBuilder.isXrayPluginInstalled()) {
                    showComposeSnackbar(
                        message = context.getString(R.string.xray_plugin_not_installed_bulletin),
                        actionLabel = context.getString(R.string.plugin),
                        onAction = {
                            context.startActivity(Intent(context, PluginManagerActivity::class.java))
                        },
                    )
                } else {
                    notifyNeedReload()
                }
            }

            fun notifyXraySettingActivated() {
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
                    item(key = "sec_providers") {
                        PrefCategory(titleRes = R.string.plugin) {
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_VLESS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_vless,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_VMESS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_vmess,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_TROJAN,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_trojan,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_SHADOWSOCKS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_shadowsocks,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_SOCKS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_socks,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_HTTP,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_http,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_WIREGUARD,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_wireguard,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_HYSTERIA2,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_hysteria2,
                                entriesRes = R.array.hysteria2_provider_entry,
                                entryValuesRes = R.array.hysteria2_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "2") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_MASQUE,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_masque,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                        }
                    }

                    item(key = "sec_xray_options") {
                        PrefCategory(titleRes = R.string.xray_plugin_category) {
                            StoreEditTextPref(
                                store = store,
                                key = Key.XRAY_HYSTERIA_PORT_HOPPING_INTERVAL,
                                icon = Icons.Rounded.Bolt,
                                titleRes = R.string.xray_hysteria_port_hopping_interval,
                                defaultValue = "30",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXraySettingActivated() },
                            )
                            StoreSwitchPref(
                                store = store,
                                key = Key.XRAY_MUX_ENABLED,
                                icon = Icons.Rounded.Layers,
                                titleRes = R.string.xray_mux_enable,
                                summaryRes = R.string.xray_mux_summary,
                                defaultValue = false,
                                onChanged = {
                                    notifyXraySettingActivated()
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
                                    onChanged = { notifyXraySettingActivated() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_MUX_XUDP_CONCURRENCY,
                                    icon = Icons.Rounded.Layers,
                                    titleRes = R.string.xray_mux_xudp_concurrency,
                                    defaultValue = "8",
                                    isNumber = true,
                                    onChanged = { notifyXraySettingActivated() },
                                )
                                if (xrayMuxXudpConc >= 0) {
                                    StoreListPref(
                                        store = store,
                                        key = Key.XRAY_MUX_XUDP_QUIC,
                                        icon = Icons.Rounded.Layers,
                                        titleRes = R.string.xray_mux_xudp_quic,
                                        entriesRes = R.array.xray_mux_xudp_quic_entry,
                                        entryValuesRes = R.array.xray_mux_xudp_quic_value,
                                        defaultValue = "reject",
                                        onChanged = { notifyXraySettingActivated() },
                                    )
                                }
                            }
                            StoreSwitchPref(
                                store = store,
                                key = Key.XRAY_FRAGMENT_ENABLED,
                                icon = Icons.Rounded.Build,
                                titleRes = R.string.xray_fragment_enable,
                                summaryRes = R.string.xray_fragment_summary,
                                defaultValue = false,
                                position = if (xrayFragment) ExpressiveGroupPosition.MIDDLE else ExpressiveGroupPosition.BOTTOM,
                                onChanged = {
                                    notifyXraySettingActivated()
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
                                    onChanged = { notifyXraySettingActivated() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_FRAGMENT_LENGTH,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_length,
                                    defaultValue = "50-100",
                                    onChanged = { notifyXraySettingActivated() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_FRAGMENT_INTERVAL,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_interval,
                                    defaultValue = "10-20",
                                    onChanged = { notifyXraySettingActivated() },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.XRAY_FRAGMENT_MAXSPLIT,
                                    icon = Icons.Rounded.Build,
                                    titleRes = R.string.xray_fragment_maxsplit,
                                    defaultValue = "10",
                                    isNumber = true,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onChanged = { notifyXraySettingActivated() },
                                )
                            }
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.xray_plugin_category),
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
