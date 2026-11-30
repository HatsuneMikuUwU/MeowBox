package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key

import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore

import io.nekohasekai.sagernet.fmt.openconnect.OpenConnectBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class OpenConnectSettingsActivity : ProfileSettingsActivity<OpenConnectBean>() {

    override fun createEntity() = OpenConnectBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val server = pbm.add(PreferenceBinding(Type.Text, Key.SERVER))
    private val flavor = pbm.add(PreferenceBinding(Type.Text, Key.FLAVOR))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val authGroup = pbm.add(PreferenceBinding(Type.Text, Key.AUTH_GROUP))
    private val reportedOS = pbm.add(PreferenceBinding(Type.Text, Key.REPORTED_OS))
    private val userAgent = pbm.add(PreferenceBinding(Type.Text, Key.USER_AGENT))
    private val allowInsecureCrypto = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE_CRYPTO))
    private val tlsInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_INSECURE))
    private val tlsServerName = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SERVER_NAME))
    private val tlsPeerFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.TLS_PEER_FINGERPRINT))
    private val certificateAuthority = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_AUTHORITY))
    private val clientCertificate = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERTIFICATE))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
    private val clientKeyPassword = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY_PASSWORD))
    private val localHostname = pbm.add(PreferenceBinding(Type.Text, Key.LOCAL_HOSTNAME))
    private val mcaCertificate = pbm.add(PreferenceBinding(Type.Text, Key.MCA_CERTIFICATE))
    private val mcaKey = pbm.add(PreferenceBinding(Type.Text, Key.MCA_KEY))
    private val mcaKeyPassword = pbm.add(PreferenceBinding(Type.Text, Key.MCA_KEY_PASSWORD))

    override fun OpenConnectBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun OpenConnectBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.OpenConnect
    override val passwordKeys: Set<String> = setOf("password", "clientKey", "clientKeyPassword", "mcaKey", "mcaKeyPassword")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        return when (key) {
            "clientKeyPassword" -> store.getString("clientKey", "").isNotBlank()
            "mcaKeyPassword" -> store.getString("mcaKey", "").isNotBlank()
            else -> true
        }
    }
}
