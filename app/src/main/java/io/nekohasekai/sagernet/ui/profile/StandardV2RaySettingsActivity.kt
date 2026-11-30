package io.nekohasekai.sagernet.ui.profile
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore

import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.http.HttpBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

abstract class StandardV2RaySettingsActivity : ProfileSettingsActivity<StandardV2RayBean>() {

    var tmpBean: StandardV2RayBean? = null

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val uuid = pbm.add(PreferenceBinding(Type.Text, Key.UUID))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val alterId = pbm.add(PreferenceBinding(Type.TextToInt, Key.ALTER_ID))
    private val encryption = pbm.add(PreferenceBinding(Type.Text, Key.ENCRYPTION))
    private val type = pbm.add(PreferenceBinding(Type.Text, Key.TYPE))
    private val host = pbm.add(PreferenceBinding(Type.Text, Key.HOST))
    private val path = pbm.add(PreferenceBinding(Type.Text, Key.PATH))
    private val packetEncoding = pbm.add(PreferenceBinding(Type.TextToInt, Key.PACKET_ENCODING))
    private val wsMaxEarlyData = pbm.add(PreferenceBinding(Type.TextToInt, Key.WS_MAX_EARLY_DATA))
    private val earlyDataHeaderName = pbm.add(PreferenceBinding(Type.Text, Key.EARLY_DATA_HEADER_NAME))
    private val security = pbm.add(PreferenceBinding(Type.Text, Key.SECURITY))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))
    private val realityPubKey = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_PUB_KEY))
    private val realityShortId = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_SHORT_ID))

    private val enableECH = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_ECH))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
    private val disableSNI = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_SNI))
    private val clientCert = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERT))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
    private val certPublicKeySha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERT_PUBLIC_KEY_SHA256))
    private val certificateSha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_FRAGMENT))
    private val tlsFragmentFallbackDelay = pbm.add(PreferenceBinding(Type.Text, Key.TLS_FRAGMENT_FALLBACK_DELAY))
    private val tlsRecordFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_RECORD_FRAGMENT))
    private val tlsSpoof = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF))
    private val tlsSpoofMethod = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF_METHOD))
    private val authenticatedLength = pbm.add(PreferenceBinding(Type.Bool, Key.AUTHENTICATED_LENGTH))
    private val httpVersion = pbm.add(PreferenceBinding(Type.TextToInt, Key.HTTP_VERSION))
    private val disableVersionFallback = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_VERSION_FALLBACK))

    private val enableMux = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_MUX))
    private val muxPadding = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_PADDING))
    private val muxType = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_TYPE))
    private val muxConcurrency = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_CONCURRENCY))
    private val muxMode = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MODE))
    private val muxMaxConnections = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MAX_CONNECTIONS))
    private val muxMinStreams = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MIN_STREAMS))
    private val muxBrutal = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_BRUTAL))
    private val muxBrutalUpMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_UP_MBPS))
    private val muxBrutalDownMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_DOWN_MBPS))

    private val xhttpMode = pbm.add(PreferenceBinding(Type.Text, Key.XHTTP_MODE))
    private val xhttpExtra = pbm.add(PreferenceBinding(Type.Text, Key.XHTTP_EXTRA))
    private val vlessEncryption = pbm.add(PreferenceBinding(Type.Text, Key.VLESS_ENCRYPTION))

    // KCP
    private val mKcpSeed = pbm.add(PreferenceBinding(Type.Text, Key.M_KCP_SEED))
    private val headerType = pbm.add(PreferenceBinding(Type.Text, Key.HEADER_TYPE))
    private val kcpMtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_MTU))
    private val kcpTti = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_TTI))
    private val kcpCwndMultiplier = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_CWND_MULTIPLIER))

    override fun StandardV2RayBean.init() {
        if (this is TrojanBean) {
            this@StandardV2RaySettingsActivity.uuid.fieldName = "password"
            this@StandardV2RaySettingsActivity.password.disable = true
        }

        tmpBean = this // copy bean
        pbm.writeToCacheAll(this)
    }

    override fun StandardV2RayBean.serialize() {
        pbm.fromCacheAll(this)
    }





    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.StandardV2Ray
    override val passwordKeys: Set<String> = setOf("uuid", "password")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val isHttp = tmpBean is HttpBean
        val isVmess = tmpBean is VMessBean && !(tmpBean as VMessBean).isVLESS
        val isVless = tmpBean is VMessBean && (tmpBean as VMessBean).isVLESS
        val network = store.getString("type", "tcp")
        val security = store.getString("security", "")
        val isTls = "tls" in security
        val disableSni = store.getBoolean("disableSNI", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        val echOn = store.getBoolean("enableECH", false)
        val muxOn = store.getBoolean("enableMux", false)
        val muxMode = store.getString("muxMode", "0").toIntOrNull() ?: 0
        val muxBrutal = store.getBoolean("muxBrutal", false)
        return when (key) {
            "type", "uuid" -> !isHttp
            "packetEncoding" -> isVmess || isVless
            "alterId", "authenticatedLength" -> isVmess
            "encryption" -> isVmess || isVless
            "vlessEncryption" -> isVless
            "username", "password", "httpVersion", "disableVersionFallback" -> isHttp
            "host" -> !isHttp && network in setOf("http", "ws", "httpupgrade", "xhttp")
            "path" -> !isHttp && network in setOf("http", "ws", "grpc", "httpupgrade", "xhttp")
            "mKcpSeed", "headerType", "kcpMtu", "kcpTti", "kcpCwndMultiplier" -> !isHttp && network == "kcp"
            "serverWsCategory" -> !isHttp && network == "ws"
            "serverXhttpCategory" -> !isHttp && network == "xhttp"
            "serverSecurityCategory", "serverTlsCamouflageCategory", "serverECHCategory" -> isTls
            "sni" -> isTls && !disableSni
            "realityShortId" -> isTls && store.getString("realityPubKey", "").isNotBlank()
            "tlsFragment" -> isTls && !recFragOn
            "tlsFragmentFallbackDelay" -> isTls && fragOn
            "tlsRecordFragment" -> isTls && !fragOn
            "tlsSpoofMethod" -> isTls && store.getString("tlsSpoof", "").isNotBlank()
            "echConfig", "echQueryServerName" -> isTls && echOn
            "muxType", "muxMode", "muxPadding", "muxBrutal" -> muxOn
            "muxConcurrency" -> muxOn && muxMode == 0
            "muxMaxConnections", "muxMinStreams" -> muxOn && muxMode != 0
            "muxBrutalUpMbps", "muxBrutalDownMbps" -> muxOn && muxBrutal
            else -> true
        }
    }

    override fun resolvePreferenceTitleRes(key: String, store: ComposePreferenceStore): Int? {
        val isVless = tmpBean is VMessBean && (tmpBean as VMessBean).isVLESS
        val network = store.getString("type", "tcp")
        return when (key) {
            "uuid" -> if (tmpBean is TrojanBean) R.string.password else null
            "encryption" -> if (isVless) R.string.xtls_flow else null
            "host" -> when (network) {
                "ws" -> R.string.ws_host
                "httpupgrade" -> R.string.http_upgrade_host
                "xhttp" -> R.string.xhttp_host
                else -> R.string.http_host
            }
            "path" -> when (network) {
                "ws" -> R.string.ws_path
                "grpc" -> R.string.grpc_service_name
                "httpupgrade" -> R.string.http_upgrade_path
                "xhttp" -> R.string.xhttp_path
                else -> R.string.http_path
            }
            else -> null
        }
    }

    override fun resolvePreferenceListOptions(key: String, store: ComposePreferenceStore): Pair<List<String>, List<String>>? {
        val isVless = tmpBean is VMessBean && (tmpBean as VMessBean).isVLESS
        if (key == "encryption" && isVless) {
            val arr = resources.getStringArray(R.array.xtls_flow_value).toList()
            return arr to arr
        }
        return null
    }
}
