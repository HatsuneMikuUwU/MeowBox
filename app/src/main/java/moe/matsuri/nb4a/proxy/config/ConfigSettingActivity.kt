package moe.matsuri.nb4a.proxy.config

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.profile.ProfileSettingsActivity

class ConfigSettingActivity : ProfileSettingsActivity<ConfigBean>() {

    override val showDialerSection: Boolean = false

    override fun createEntity() = ConfigBean()

    override fun ConfigBean.init() {
        DataStore.profileCacheStore.putString(Key.CONFIG_TYPE, (type ?: 0).toString())
        DataStore.profileName = name
        DataStore.serverConfig = config
    }

    override fun ConfigBean.serialize() {
        type = DataStore.profileCacheStore.getString(Key.CONFIG_TYPE, "0")?.toIntOrNull() ?: 0
        name = DataStore.profileName
        config = DataStore.serverConfig
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Config
    override val passwordKeys: Set<String> = emptySet()
}
