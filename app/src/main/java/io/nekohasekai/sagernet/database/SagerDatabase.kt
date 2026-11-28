package io.nekohasekai.sagernet.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.fmt.gson.GsonConverters
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@Database(
    entities = [ProxyGroup::class, ProxyEntity::class, RuleEntity::class],
    version = 10,
    autoMigrations = [
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 10)
    ]
)
@TypeConverters(value = [KryoConverters::class, GsonConverters::class])
abstract class SagerDatabase : RoomDatabase() {

    companion object {
        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val existing = HashSet<String>()
                db.query("PRAGMA table_info(`rules`)").use { cursor ->
                    val nameIdx = cursor.getColumnIndex("name")
                    while (cursor.moveToNext()) {
                        if (nameIdx >= 0) existing.add(cursor.getString(nameIdx))
                    }
                }
                val columns = listOf(
                    "action" to "TEXT NOT NULL DEFAULT ''",
                    "invert" to "INTEGER NOT NULL DEFAULT 0",
                    "ssid" to "TEXT NOT NULL DEFAULT ''",
                    "bssid" to "TEXT NOT NULL DEFAULT ''",
                    "clashMode" to "TEXT NOT NULL DEFAULT ''",
                    "clientType" to "TEXT NOT NULL DEFAULT ''",
                    "networkType" to "TEXT NOT NULL DEFAULT ''",
                    "networkIsExpensive" to "INTEGER NOT NULL DEFAULT 0",
                    "overrideAddress" to "TEXT NOT NULL DEFAULT ''",
                    "overridePort" to "INTEGER NOT NULL DEFAULT 0",
                    "tlsFragment" to "INTEGER NOT NULL DEFAULT 0",
                    "tlsFragmentFallbackDelay" to "TEXT NOT NULL DEFAULT ''",
                    "tlsRecordFragment" to "INTEGER NOT NULL DEFAULT 0",
                    "tlsSpoof" to "TEXT NOT NULL DEFAULT ''",
                    "tlsSpoofMethod" to "TEXT NOT NULL DEFAULT ''",
                    "resolveStrategy" to "TEXT NOT NULL DEFAULT ''",
                    "resolveDisableCache" to "INTEGER NOT NULL DEFAULT 0",
                    "resolveRewriteTTL" to "INTEGER NOT NULL DEFAULT 0",
                    "resolveClientSubnet" to "TEXT NOT NULL DEFAULT ''",
                    "sniffTimeout" to "TEXT NOT NULL DEFAULT ''",
                    "sniffers" to "TEXT NOT NULL DEFAULT ''",
                    "customDnsConfig" to "TEXT NOT NULL DEFAULT ''",
                )
                for ((col, def) in columns) {
                    if (col !in existing) {
                        db.execSQL("ALTER TABLE `rules` ADD COLUMN `$col` $def")
                    }
                }
            }
        }

        @OptIn(DelicateCoroutinesApi::class)
        @Suppress("EXPERIMENTAL_API_USAGE")
        val instance by lazy {
            SagerNet.application.getDatabasePath(Key.DB_PROFILE).parentFile?.mkdirs()
            Room.databaseBuilder(SagerNet.application, SagerDatabase::class.java, Key.DB_PROFILE)
                .addMigrations(MIGRATION_9_10)
                .setJournalMode(JournalMode.TRUNCATE)
                .allowMainThreadQueries()
                .enableMultiInstanceInvalidation()
                .fallbackToDestructiveMigration(true)
                .setQueryExecutor { GlobalScope.launch { it.run() } }
                .build()
        }

        val groupDao get() = instance.groupDao()
        val proxyDao get() = instance.proxyDao()
        val rulesDao get() = instance.rulesDao()

    }

    abstract fun groupDao(): ProxyGroup.Dao
    abstract fun proxyDao(): ProxyEntity.Dao
    abstract fun rulesDao(): RuleEntity.Dao

}
