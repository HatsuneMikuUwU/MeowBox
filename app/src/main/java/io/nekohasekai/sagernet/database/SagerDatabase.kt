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
    entities = [
        ProxyGroup::class,
        ProxyEntity::class,
        RuleEntity::class,
        AssetEntity::class,
    ],
    version = 18,
    autoMigrations = [
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 18),
    ]
)
@TypeConverters(value = [KryoConverters::class, GsonConverters::class])
abstract class SagerDatabase : RoomDatabase() {

    companion object {
        private fun getExistingColumns(db: SupportSQLiteDatabase, table: String): Set<String> {
            val existing = HashSet<String>()
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIdx >= 0) existing.add(cursor.getString(nameIdx))
                }
            }
            return existing
        }

        private fun addMissingColumns(
            db: SupportSQLiteDatabase,
            table: String,
            columns: List<Pair<String, String>>,
        ) {
            val existing = getExistingColumns(db, table)
            for ((col, def) in columns) {
                if (col !in existing) {
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `$col` $def")
                }
            }
        }

        private fun migrateToV12(db: SupportSQLiteDatabase) {
            addMissingColumns(
                db,
                "proxy_groups",
                listOf(
                    "outboundDns" to "TEXT",
                ),
            )
            addMissingColumns(
                db,
                "proxy_entities",
                listOf(
                    "directBean" to "BLOB",
                    "tailscaleBean" to "BLOB",
                    "tailcatBean" to "BLOB",
                    "masqueBean" to "BLOB",
                    "openVPNBean" to "BLOB",
                    "openConnectBean" to "BLOB",
                    "proxySetBean" to "BLOB",
                    "trustTunnelBean" to "BLOB",
                    "shadowQUICBean" to "BLOB",
                    "customPluginBean" to "BLOB",
                    "awgBean" to "BLOB",
                    "masterDnsVPNBean" to "BLOB",
                    "byeDPIBean" to "BLOB",
                ),
            )
            addMissingColumns(
                db,
                "rules",
                listOf(
                    "action" to "TEXT NOT NULL DEFAULT ''",
                    "invert" to "INTEGER NOT NULL DEFAULT 0",
                    "ssid" to "TEXT NOT NULL DEFAULT ''",
                    "bssid" to "TEXT NOT NULL DEFAULT ''",
                    "clashMode" to "TEXT NOT NULL DEFAULT ''",
                    "clientType" to "TEXT NOT NULL DEFAULT ''",
                    "packageNameRegex" to "TEXT NOT NULL DEFAULT ''",
                    "networkType" to "TEXT NOT NULL DEFAULT ''",
                    "networkIsExpensive" to "INTEGER NOT NULL DEFAULT 0",
                    "networkInterfaceAddress" to "TEXT NOT NULL DEFAULT ''",
                    "dnsOnly" to "INTEGER NOT NULL DEFAULT 0",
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
                ),
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `assets` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`url` TEXT NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`version` TEXT NOT NULL DEFAULT '', " +
                    "`autoUpdateDelay` INTEGER NOT NULL DEFAULT 0, " +
                    "`lastUpdated` INTEGER NOT NULL DEFAULT 0)"
            )
        }

        private val MIGRATION_9_18 = object : Migration(9, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_10_18 = object : Migration(10, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_11_18 = object : Migration(11, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_12_18 = object : Migration(12, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_13_18 = object : Migration(13, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_14_18 = object : Migration(14, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_15_18 = object : Migration(15, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_16_18 = object : Migration(16, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateToV12(db)
            }
        }

        @OptIn(DelicateCoroutinesApi::class)
        @Suppress("EXPERIMENTAL_API_USAGE")
        val instance by lazy {
            SagerNet.application.getDatabasePath(Key.DB_PROFILE).parentFile?.mkdirs()
            Room.databaseBuilder(SagerNet.application, SagerDatabase::class.java, Key.DB_PROFILE)
                .addMigrations(MIGRATION_9_18, MIGRATION_10_18, MIGRATION_11_18, MIGRATION_12_18, MIGRATION_13_18, MIGRATION_14_18, MIGRATION_15_18, MIGRATION_16_18, MIGRATION_17_18)
                .setJournalMode(JournalMode.TRUNCATE)
                .allowMainThreadQueries()
                .enableMultiInstanceInvalidation()
                .fallbackToDestructiveMigration(true)
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .setQueryExecutor { GlobalScope.launch { it.run() } }
                .build()
        }

        val groupDao get() = instance.groupDao()
        val proxyDao get() = instance.proxyDao()
        val rulesDao get() = instance.rulesDao()
        val assetDao get() = instance.assetDao()

    }

    abstract fun groupDao(): ProxyGroup.Dao
    abstract fun proxyDao(): ProxyEntity.Dao
    abstract fun rulesDao(): RuleEntity.Dao
    abstract fun assetDao(): AssetEntity.Dao

}
