package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.fmt.shadowquic.ShadowQUICBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class ShadowQUICSettingsActivity : ProfileSettingsActivity<ShadowQUICBean>() {

    override fun createEntity() = ShadowQUICBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, "name"))
    private val subProtocol = pbm.add(PreferenceBinding(Type.TextToInt, "subProtocol"))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, "serverAddress"))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, "serverPort"))
    private val username = pbm.add(PreferenceBinding(Type.Text, "username"))
    private val password = pbm.add(PreferenceBinding(Type.Text, "password"))
    private val sni = pbm.add(PreferenceBinding(Type.Text, "sni"))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, "alpn"))
    private val initialMTU = pbm.add(PreferenceBinding(Type.TextToInt, "initialMTU"))
    private val minimumMTU = pbm.add(PreferenceBinding(Type.TextToInt, "minimumMTU"))
    private val congestionControl = pbm.add(PreferenceBinding(Type.Text, "congestionControl"))
    private val zeroRTT = pbm.add(PreferenceBinding(Type.Bool, "zeroRTT"))
    private val udpOverStream = pbm.add(PreferenceBinding(Type.Bool, "udpOverStream"))
    private val gso = pbm.add(PreferenceBinding(Type.Bool, "gso"))
    private val keepAliveInterval = pbm.add(PreferenceBinding(Type.TextToInt, "keepAliveInterval"))
    private val mtuDiscovery = pbm.add(PreferenceBinding(Type.Bool, "mtuDiscovery"))
    private val blackholeDetection = pbm.add(PreferenceBinding(Type.Bool, "blackholeDetection"))
    private val hopInterval = pbm.add(PreferenceBinding(Type.Text, "hopInterval"))
    private val hopIntervalJitter = pbm.add(PreferenceBinding(Type.Text, "hopIntervalJitter"))
    private val extraPaths = pbm.add(PreferenceBinding(Type.Text, "extraPaths"))
    private val maxPaths = pbm.add(PreferenceBinding(Type.TextToInt, "maxPaths"))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, "certificates"))

    override fun ShadowQUICBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun ShadowQUICBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.ShadowQUIC
    override val passwordKeys: Set<String> = setOf("password")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val isSunny = (store.getString("subProtocol", "0").toIntOrNull() ?: 0) == ShadowQUICBean.SUB_PROTOCOL_SUNNY_QUIC
        return when (key) {
            "hopInterval" -> !isSunny
            "hopIntervalJitter" -> !isSunny && store.getString("hopInterval", "").isNotBlank()
            "blackholeDetection" -> !isSunny && store.getBoolean("mtuDiscovery", false)
            "extraPaths", "certificates" -> isSunny
            "maxPaths" -> isSunny && store.getString("extraPaths", "").isNotBlank()
            else -> true
        }
    }
}
