package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.fmt.masque.MASQUEBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class MASQUESettingsActivity : ProfileSettingsActivity<MASQUEBean>() {

    override fun createEntity() = MASQUEBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, "name"))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, "serverAddress"))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, "serverPort"))
    private val username = pbm.add(PreferenceBinding(Type.Text, "username"))
    private val password = pbm.add(PreferenceBinding(Type.Text, "password"))
    private val path = pbm.add(PreferenceBinding(Type.Text, "path"))
    private val httpVersion = pbm.add(PreferenceBinding(Type.TextToInt, "httpVersion"))
    private val disableVersionFallback = pbm.add(PreferenceBinding(Type.Bool, "disableVersionFallback"))
    private val mtu = pbm.add(PreferenceBinding(Type.TextToInt, "mtu"))
    private val enableTLS = pbm.add(PreferenceBinding(Type.Bool, "enableTLS"))
    private val sni = pbm.add(PreferenceBinding(Type.Text, "sni"))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, "allowInsecure"))
    private val disableSNI = pbm.add(PreferenceBinding(Type.Bool, "disableSNI"))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, "alpn"))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, "certificates"))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, "utlsFingerprint"))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, "echConfig"))
    private val headers = pbm.add(PreferenceBinding(Type.Text, "headers"))
    private val certPublicKeySha256 = pbm.add(PreferenceBinding(Type.Text, "certPublicKeySha256"))
    private val clientCert = pbm.add(PreferenceBinding(Type.Text, "clientCert"))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, "clientKey"))
    private val enableECH = pbm.add(PreferenceBinding(Type.Bool, "enableECH"))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, "echQueryServerName"))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, "tlsFragment"))
    private val tlsFragmentFallbackDelay = pbm.add(PreferenceBinding(Type.Text, "tlsFragmentFallbackDelay"))
    private val tlsRecordFragment = pbm.add(PreferenceBinding(Type.Bool, "tlsRecordFragment"))
    private val tlsSpoof = pbm.add(PreferenceBinding(Type.Text, "tlsSpoof"))
    private val tlsSpoofMethod = pbm.add(PreferenceBinding(Type.Text, "tlsSpoofMethod"))

    override fun MASQUEBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun MASQUEBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.MASQUE
    override val passwordKeys: Set<String> = setOf("password", "clientKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val tlsOn = store.getBoolean("enableTLS", true)
        val disableSni = store.getBoolean("disableSNI", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        return when (key) {
            "sni" -> tlsOn && !disableSni
            "allowInsecure", "disableSNI", "alpn", "certificates",
            "clientCert", "clientKey", "certPublicKeySha256", "utlsFingerprint",
            "enableECH", "tlsSpoof" -> tlsOn
            "echConfig", "echQueryServerName" -> tlsOn && store.getBoolean("enableECH", false)
            "tlsFragment" -> tlsOn && !recFragOn
            "tlsFragmentFallbackDelay" -> tlsOn && fragOn
            "tlsRecordFragment" -> tlsOn && !fragOn
            "tlsSpoofMethod" -> tlsOn && store.getString("tlsSpoof", "").isNotBlank()
            else -> true
        }
    }
}
