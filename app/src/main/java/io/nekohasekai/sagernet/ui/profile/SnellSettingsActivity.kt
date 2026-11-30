package io.nekohasekai.sagernet.ui.profile
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore

import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.fmt.snell.SnellBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class SnellSettingsActivity : ProfileSettingsActivity<SnellBean>() {

    override fun createEntity() = SnellBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val psk = pbm.add(PreferenceBinding(Type.Text, Key.PSK))
    private val userKey = pbm.add(PreferenceBinding(Type.Text, Key.USER_KEY))
    private val version = pbm.add(PreferenceBinding(Type.TextToInt, Key.VERSION))
    private val network = pbm.add(PreferenceBinding(Type.Text, Key.NETWORK))
    private val obfsMode = pbm.add(PreferenceBinding(Type.Text, Key.OBFS_MODE))
    private val obfsHost = pbm.add(PreferenceBinding(Type.Text, Key.OBFS_HOST))
    private val mode = pbm.add(PreferenceBinding(Type.Text, Key.MODE))
    private val reuse = pbm.add(PreferenceBinding(Type.Bool, Key.REUSE))

    override fun SnellBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun SnellBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Snell
    override val passwordKeys: Set<String> = setOf("psk", "userKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val ver = store.getString("version", "4").toIntOrNull() ?: 4
        val isV6 = ver == 6
        val obfsMode = store.getString("obfsMode", "")
        return when (key) {
            "userKey", "reuse" -> ver >= 4
            "obfsMode" -> !isV6
            "obfsHost" -> !isV6 && obfsMode.isNotBlank() && !obfsMode.equals("off", ignoreCase = true)
            else -> true
        }
    }

    override fun resolvePreferenceListOptions(key: String, store: ComposePreferenceStore): Pair<List<String>, List<String>>? {
        val ver = store.getString("version", "4").toIntOrNull() ?: 4
        return when (key) {
            "network" -> if (ver <= 2) listOf("Auto", "TCP") to listOf("", "tcp") else null
            "obfsMode" -> if (ver in 4..5) listOf("None", "HTTP") to listOf("", "http") else null
            else -> null
        }
    }

}
