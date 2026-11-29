package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore

import io.nekohasekai.sagernet.fmt.tailscale.TailscaleBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class TailscaleSettingsActivity : ProfileSettingsActivity<TailscaleBean>() {

    override fun createEntity() = TailscaleBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, "name"))
    private val stateDirectory = pbm.add(PreferenceBinding(Type.Text, "stateDirectory"))
    private val authKey = pbm.add(PreferenceBinding(Type.Text, "authKey"))
    private val controlURL = pbm.add(PreferenceBinding(Type.Text, "controlURL"))
    private val ephemeral = pbm.add(PreferenceBinding(Type.Bool, "ephemeral"))
    private val hostname = pbm.add(PreferenceBinding(Type.Text, "hostname"))
    private val acceptRoutes = pbm.add(PreferenceBinding(Type.Bool, "acceptRoutes"))
    private val exitNode = pbm.add(PreferenceBinding(Type.Text, "exitNode"))
    private val exitNodeAllowLANAccess = pbm.add(PreferenceBinding(Type.Bool, "exitNodeAllowLANAccess"))
    private val advertiseRoutes = pbm.add(PreferenceBinding(Type.Text, "advertiseRoutes"))
    private val advertiseExitNode = pbm.add(PreferenceBinding(Type.Bool, "advertiseExitNode"))
    private val advertiseTags = pbm.add(PreferenceBinding(Type.Text, "advertiseTags"))
    private val listenPort = pbm.add(PreferenceBinding(Type.TextToInt, "listenPort"))
    private val taildropDirectory = pbm.add(PreferenceBinding(Type.Text, "taildropDirectory"))
    private val sshServer = pbm.add(PreferenceBinding(Type.Bool, "sshServer"))

    override fun TailscaleBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun TailscaleBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Tailscale
    override val passwordKeys: Set<String> = setOf("authKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        return when (key) {
            "exitNodeAllowLANAccess" -> store.getString("exitNode", "").isNotBlank()
            else -> true
        }
    }
}
