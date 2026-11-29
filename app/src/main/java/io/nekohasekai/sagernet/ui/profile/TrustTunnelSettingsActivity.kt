package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.fmt.trusttunnel.TrustTunnelBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class TrustTunnelSettingsActivity : ProfileSettingsActivity<TrustTunnelBean>() {

    override fun createEntity() = TrustTunnelBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, "name"))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, "serverAddress"))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, "serverPort"))
    private val username = pbm.add(PreferenceBinding(Type.Text, "username"))
    private val password = pbm.add(PreferenceBinding(Type.Text, "password"))
    private val healthCheck = pbm.add(PreferenceBinding(Type.Bool, "healthCheck"))
    private val quic = pbm.add(PreferenceBinding(Type.Bool, "quic"))
    private val quicCongestionControl = pbm.add(PreferenceBinding(Type.Text, "quicCongestionControl"))
    private val serverName = pbm.add(PreferenceBinding(Type.Text, "serverName"))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, "allowInsecure"))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, "alpn"))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, "certificates"))
    private val certificateSha256 = pbm.add(PreferenceBinding(Type.Text, "certificateSha256"))
    private val certPublicKeySha256 = pbm.add(PreferenceBinding(Type.Text, "certPublicKeySha256"))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, "utlsFingerprint"))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, "tlsFragment"))
    private val tlsFragmentFallbackDelay = pbm.add(PreferenceBinding(Type.Text, "tlsFragmentFallbackDelay"))
    private val tlsRecordFragment = pbm.add(PreferenceBinding(Type.Bool, "tlsRecordFragment"))
    private val tlsSpoof = pbm.add(PreferenceBinding(Type.Text, "tlsSpoof"))
    private val tlsSpoofMethod = pbm.add(PreferenceBinding(Type.Text, "tlsSpoofMethod"))
    private val ech = pbm.add(PreferenceBinding(Type.Bool, "ech"))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, "echConfig"))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, "echQueryServerName"))
    private val clientCert = pbm.add(PreferenceBinding(Type.Text, "clientCert"))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, "clientKey"))

    override fun TrustTunnelBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun TrustTunnelBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.TrustTunnel
    override val passwordKeys: Set<String> = setOf("password", "clientKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val quicOn = store.getBoolean("quic", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        val echOn = store.getBoolean("ech", false)
        return when (key) {
            "quicCongestionControl" -> quicOn
            "utlsFingerprint", "tlsSpoof" -> !quicOn
            "tlsSpoofMethod" -> !quicOn && store.getString("tlsSpoof", "").isNotBlank()
            "tlsFragment" -> !quicOn && !recFragOn
            "tlsFragmentFallbackDelay" -> !quicOn && fragOn
            "tlsRecordFragment" -> !quicOn && !fragOn
            "echConfig", "echQueryServerName" -> echOn
            else -> true
        }
    }
}
