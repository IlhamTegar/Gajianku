package com.zeichi01.gajianku.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.zeichi01.gajianku.data.local.dao.AllocationDao
import com.zeichi01.gajianku.data.local.dao.CategoryDao
import com.zeichi01.gajianku.data.local.dao.DeficitDao
import com.zeichi01.gajianku.data.local.dao.EmergencyFundDao
import com.zeichi01.gajianku.data.local.dao.IncomeUndoEffectDao
import com.zeichi01.gajianku.data.local.dao.MandatorySavingsLedgerDao
import com.zeichi01.gajianku.data.local.dao.ExpenseDao
import com.zeichi01.gajianku.data.local.dao.NotificationDao
import com.zeichi01.gajianku.data.local.dao.PresetDao
import com.zeichi01.gajianku.data.local.dao.SavingsTargetDao
import com.zeichi01.gajianku.data.local.dao.UserDao
import com.zeichi01.gajianku.data.local.entity.AllocationItem
import com.zeichi01.gajianku.data.local.entity.AppNotification
import com.zeichi01.gajianku.data.local.entity.Category
import com.zeichi01.gajianku.data.local.entity.DeficitHistory
import com.zeichi01.gajianku.data.local.entity.EmergencyFund
import com.zeichi01.gajianku.data.local.entity.EmergencyFundHistory
import com.zeichi01.gajianku.data.local.entity.Expense
import com.zeichi01.gajianku.data.local.entity.GlobalDeficit
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import com.zeichi01.gajianku.data.local.entity.IncomeUndoEffect
import com.zeichi01.gajianku.data.local.entity.MandatorySavingsLedgerEntry
import com.zeichi01.gajianku.data.local.entity.Preset
import com.zeichi01.gajianku.data.local.entity.PresetItem
import com.zeichi01.gajianku.data.local.entity.SalaryAllocation
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.data.local.entity.User

@Database(
    entities = [
        User::class,
        Category::class,
        Preset::class,
        PresetItem::class,
        SavingsTarget::class,
        SalaryAllocation::class,
        AllocationItem::class,
        GlobalDeficit::class,
        DeficitHistory::class,
        IncomingNotification::class,
        AppNotification::class,
        EmergencyFund::class,
        EmergencyFundHistory::class,
        Expense::class,
        IncomeUndoEffect::class,
        MandatorySavingsLedgerEntry::class
    ],
    version = 14,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun presetDao(): PresetDao
    abstract fun savingsTargetDao(): SavingsTargetDao
    abstract fun allocationDao(): AllocationDao
    abstract fun deficitDao(): DeficitDao
    abstract fun notificationDao(): NotificationDao
    abstract fun incomeUndoEffectDao(): IncomeUndoEffectDao
    abstract fun mandatorySavingsLedgerDao(): MandatorySavingsLedgerDao
    abstract fun emergencyFundDao(): EmergencyFundDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE incoming_notifications ADD COLUMN dedupeKey TEXT DEFAULT NULL"
                )
                db.execSQL(
                    "ALTER TABLE incoming_notifications ADD COLUMN unallocatedAmount INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_incoming_notifications_dedupeKey ON incoming_notifications(dedupeKey)"
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN payday INTEGER DEFAULT NULL")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS income_undo_effects (
                        notificationId INTEGER NOT NULL,
                        fieldKey TEXT NOT NULL,
                        beforeValue TEXT,
                        afterValue TEXT,
                        PRIMARY KEY(notificationId, fieldKey),
                        FOREIGN KEY(notificationId) REFERENCES incoming_notifications(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_income_undo_effects_notificationId ON income_undo_effects(notificationId)"
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE incoming_notifications ADD COLUMN undoAvailable INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE users ADD COLUMN otherIncomeEmergencyPercent INTEGER NOT NULL DEFAULT 50"
                )
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE incoming_notifications ADD COLUMN parseError TEXT")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS mandatory_savings_ledger (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        notificationId INTEGER NOT NULL,
                        amount INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_mandatory_savings_ledger_notificationId ON mandatory_savings_ledger(notificationId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_mandatory_savings_ledger_createdAt ON mandatory_savings_ledger(createdAt)"
                )
                db.execSQL(
                    "INSERT INTO mandatory_savings_ledger(notificationId, amount, createdAt) " +
                        "SELECT id, unallocatedAmount, createdAt FROM incoming_notifications " +
                        "WHERE unallocatedAmount > 0 AND status = 'PROCESSED'"
                )
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE mandatory_savings_ledger_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        notificationId INTEGER,
                        amount INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO mandatory_savings_ledger_new(id, notificationId, amount, createdAt) " +
                        "SELECT id, notificationId, amount, createdAt FROM mandatory_savings_ledger"
                )
                db.execSQL("DROP TABLE mandatory_savings_ledger")
                db.execSQL("ALTER TABLE mandatory_savings_ledger_new RENAME TO mandatory_savings_ledger")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_mandatory_savings_ledger_notificationId ON mandatory_savings_ledger(notificationId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_mandatory_savings_ledger_createdAt ON mandatory_savings_ledger(createdAt)"
                )
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE incoming_notifications ADD COLUMN processedAt INTEGER DEFAULT NULL"
                )
                db.execSQL(
                    "UPDATE incoming_notifications SET processedAt = createdAt " +
                        "WHERE status = 'PROCESSED' AND processedAt IS NULL"
                )
            }
        }

        internal val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13,
            MIGRATION_13_14
        )

        private const val DATABASE_NAME = "gajianku.db"
        const val DATABASE_VERSION = 14

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun closeInstance() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
