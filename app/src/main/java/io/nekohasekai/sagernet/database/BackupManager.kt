package io.nekohasekai.sagernet.database

import android.os.Parcelable
import android.util.Base64
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.preference.KeyValuePair
import io.nekohasekai.sagernet.database.preference.PublicDatabase
import io.nekohasekai.sagernet.ktx.marshall
import io.nekohasekai.sagernet.ktx.unmarshall
import io.nekohasekai.sagernet.ui.theme.Appearance
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    data class BackupPayload(
        val version: Int,
        val groups: List<ProxyGroup>?,
        val profiles: List<ProxyEntity>?,
        val rules: List<RuleEntity>?,
        val settings: List<KeyValuePair>?,
        val appearance: JSONObject? = null,
    ) {
        val hasGroups: Boolean get() = groups != null || profiles != null
        val hasRules: Boolean get() = rules != null
        val hasSettings: Boolean get() = settings != null || appearance != null
    }

    @Suppress("UNCHECKED_CAST")
    private val ruleCreator: Parcelable.Creator<RuleEntity> by lazy {
        RuleEntity::class.java.getField("CREATOR").get(null) as Parcelable.Creator<RuleEntity>
    }

    fun exportBackup(
        backupGroups: Boolean,
        backupRules: Boolean,
        backupSettings: Boolean,
    ): String {
        val root = JSONObject().apply {
            put("version", 1)
            if (backupGroups) {
                put(
                    "groups",
                    JSONArray().apply {
                        SagerDatabase.groupDao.allGroups().forEach { group ->
                            put(Base64.encodeToString(group.marshall(), Base64.NO_WRAP))
                        }
                    },
                )
                put(
                    "profiles",
                    JSONArray().apply {
                        SagerDatabase.proxyDao.getAll().forEach { profile ->
                            put(Base64.encodeToString(profile.marshall(), Base64.NO_WRAP))
                        }
                    },
                )
            }
            if (backupRules) {
                put(
                    "rules",
                    JSONArray().apply {
                        SagerDatabase.rulesDao.allRules().forEach { rule ->
                            put(Base64.encodeToString(rule.marshall(), Base64.NO_WRAP))
                        }
                    },
                )
            }
            if (backupSettings) {
                put(
                    "settings",
                    JSONArray().apply {
                        PublicDatabase.kvPairDao.all().forEach { kv ->
                            put(Base64.encodeToString(kv.marshall(), Base64.NO_WRAP))
                        }
                    },
                )
                put("appearance", Appearance.exportToJson())
            }
        }
        return root.toString(2)
    }

    fun parseBackup(jsonText: String): BackupPayload {
        val trimmed = jsonText.trim()
        if (trimmed.isEmpty()) error("Empty backup file")
        val root = JSONObject(trimmed)
        val version = root.optInt("version", 1)

        val groups = root.optJSONArray("groups")?.let { arr ->
            List(arr.length()) { i ->
                Base64.decode(arr.getString(i), Base64.DEFAULT)
                    .unmarshall(ProxyGroup.CREATOR::createFromParcel)
            }
        }
        val profiles = root.optJSONArray("profiles")?.let { arr ->
            List(arr.length()) { i ->
                Base64.decode(arr.getString(i), Base64.DEFAULT)
                    .unmarshall(ProxyEntity.CREATOR::createFromParcel)
            }
        }
        val rules = root.optJSONArray("rules")?.let { arr ->
            List(arr.length()) { i ->
                Base64.decode(arr.getString(i), Base64.DEFAULT)
                    .unmarshall(ruleCreator::createFromParcel)
            }
        }
        val settings = root.optJSONArray("settings")?.let { arr ->
            List(arr.length()) { i ->
                Base64.decode(arr.getString(i), Base64.DEFAULT)
                    .unmarshall(KeyValuePair.CREATOR::createFromParcel)
            }
        }
        val appearance = root.optJSONObject("appearance")

        if (groups == null && profiles == null && rules == null && settings == null && appearance == null) {
            error("Invalid backup file: no backup data found")
        }

        return BackupPayload(
            version = version,
            groups = groups,
            profiles = profiles,
            rules = rules,
            settings = settings,
            appearance = appearance,
        )
    }

    suspend fun restoreBackup(
        payload: BackupPayload,
        restoreGroups: Boolean,
        restoreRules: Boolean,
        restoreSettings: Boolean,
    ) {
        if (DataStore.serviceState.canStop) {
            SagerNet.stopService()
        }

        if (restoreSettings) {
            if (payload.settings != null) {
                PublicDatabase.kvPairDao.reset()
                if (payload.settings.isNotEmpty()) {
                    PublicDatabase.kvPairDao.insert(payload.settings)
                }
            }
            if (payload.appearance != null) {
                Appearance.importFromJson(payload.appearance)
            }
        }

        if (restoreGroups && payload.hasGroups) {
            SagerDatabase.proxyDao.reset()
            SagerDatabase.groupDao.reset()
            val groupsToInsert = payload.groups.orEmpty()
            if (groupsToInsert.isNotEmpty()) {
                SagerDatabase.groupDao.insert(groupsToInsert)
            } else {
                SagerDatabase.groupDao.createGroup(ProxyGroup(ungrouped = true))
            }
            val profilesToInsert = payload.profiles.orEmpty()
            if (profilesToInsert.isNotEmpty()) {
                SagerDatabase.proxyDao.insert(profilesToInsert)
            }

            val allGroups = SagerDatabase.groupDao.allGroups()
            val currentGroup = allGroups.firstOrNull { it.id == DataStore.selectedGroup } ?: allGroups.firstOrNull()
            if (currentGroup != null) {
                DataStore.selectedGroup = currentGroup.id
                GroupManager.postReload(currentGroup.id)
                val firstProfile = SagerDatabase.proxyDao.getByGroup(currentGroup.id).firstOrNull()
                if (SagerDatabase.proxyDao.getById(DataStore.selectedProxy) == null) {
                    DataStore.selectedProxy = firstProfile?.id ?: 0L
                }
            }
        }

        if (restoreRules && payload.rules != null) {
            SagerDatabase.rulesDao.reset()
            if (payload.rules.isNotEmpty()) {
                SagerDatabase.rulesDao.insert(payload.rules)
            }
        }
    }
}
