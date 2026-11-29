package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.plugin.CustomPluginBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.components.parseApprovedPluginIds
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class CustomPluginSettingsActivity : ProfileSettingsActivity<CustomPluginBean>() {

    override fun createEntity() = CustomPluginBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, "name"))
    private val pluginId = pbm.add(PreferenceBinding(Type.Text, "pluginId"))
    private val commandArgs = pbm.add(PreferenceBinding(Type.Text, "commandArgs"))
    private val configFileName = pbm.add(PreferenceBinding(Type.Text, "configFileName"))
    private val config = pbm.add(PreferenceBinding(Type.Text, "config"))
    private val environment = pbm.add(PreferenceBinding(Type.Text, "environment"))
    private val supportProtect = pbm.add(PreferenceBinding(Type.Bool, "supportProtect"))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, "serverAddress"))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, "serverPort"))

    override fun CustomPluginBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun CustomPluginBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.CustomPlugin

    override fun resolvePreferenceListOptions(
        key: String,
        store: ComposePreferenceStore,
    ): Pair<List<String>, List<String>>? {
        if (key != "pluginId") return null
        val approvedIds = parseApprovedPluginIds(DataStore.approvedCustomPluginIds).sorted()
        val current = store.getString("pluginId", "").trim()
        val entries = mutableListOf<String>()
        val values = mutableListOf<String>()
        if (current.isNotEmpty() && current !in approvedIds) {
            entries += getString(R.string.custom_plugin_not_approved_summary, current)
            values += current
        }
        for (id in approvedIds) {
            entries += id
            values += id
        }
        return entries to values
    }
}
