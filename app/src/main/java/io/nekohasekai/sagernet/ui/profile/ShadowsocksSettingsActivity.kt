package io.nekohasekai.sagernet.ui.profile
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore

import android.os.Bundle
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type
import io.nekohasekai.sagernet.R


class ShadowsocksSettingsActivity : ProfileSettingsActivity<ShadowsocksBean>() {

    override fun createEntity() = ShadowsocksBean()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val method = pbm.add(PreferenceBinding(Type.Text, Key.METHOD))
    private val pluginName =
        pbm.add(PreferenceBinding(Type.Text, Key.PLUGIN_NAME).apply { disable = true })
    private val pluginConfig =
        pbm.add(PreferenceBinding(Type.Text, Key.PLUGIN_CONFIG).apply { disable = true })
    private val sUoT = pbm.add(PreferenceBinding(Type.Bool, Key.S_UO_T))
    private val enableMux = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_MUX))
    private val muxType = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_TYPE))
    private val muxConcurrency = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_CONCURRENCY))
    private val muxMode = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MODE))
    private val muxMaxConnections = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MAX_CONNECTIONS))
    private val muxMinStreams = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MIN_STREAMS))
    private val muxPadding = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_PADDING))
    private val muxBrutal = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_BRUTAL))
    private val muxBrutalUpMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_UP_MBPS))
    private val muxBrutalDownMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_DOWN_MBPS))

    override fun ShadowsocksBean.init() {
        pbm.writeToCacheAll(this)

        DataStore.profileCacheStore.putString("pluginName", plugin.substringBefore(";"))
        DataStore.profileCacheStore.putString("pluginConfig", plugin.substringAfter(";"))
    }

    override fun ShadowsocksBean.serialize() {
        pbm.fromCacheAll(this)

        val pn = pluginName.readStringFromCache()
        val pc = pluginConfig.readStringFromCache()
        plugin = if (pn.isNotBlank()) "$pn;$pc" else ""
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Shadowsocks
    override val passwordKeys: Set<String> = setOf("password")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val muxOn = store.getBoolean("enableMux", false)
        val muxMode = store.getString("muxMode", "0").toIntOrNull() ?: 0
        val muxBrutal = store.getBoolean("muxBrutal", false)
        return when (key) {
            "pluginConfig" -> store.getString("pluginName", "").isNotBlank()
            "muxType", "muxMode", "muxPadding", "muxBrutal" -> muxOn
            "muxConcurrency" -> muxOn && muxMode == 0
            "muxMaxConnections", "muxMinStreams" -> muxOn && muxMode != 0
            "muxBrutalUpMbps", "muxBrutalDownMbps" -> muxOn && muxBrutal
            else -> true
        }
    }
}
