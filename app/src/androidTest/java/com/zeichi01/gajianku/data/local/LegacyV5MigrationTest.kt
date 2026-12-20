package com.zeichi01.gajianku.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LegacyV5MigrationTest {

    @Test
    fun migratesVersion5DatabaseTo14WithoutLosingExistingData() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "migration-v5-to-v14-test.db"
        context.deleteDatabase(databaseName)
        createVersion5Fixture(context, databaseName)

        val database = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            databaseName
        )
            .addMigrations(*AppDatabase.ALL_MIGRATIONS)
            .build()

        try {
            val user = database.userDao().getUserOnce()
            assertEquals("Rina", user?.name)
            assertEquals(4_500_000L, user?.monthlySalary)
            assertEquals(1L, user?.activePresetId)
            assertNull(user?.payday)
            assertEquals(50, user?.otherIncomeEmergencyPercent)

            val notification = database.notificationDao().getIncomingById(21L)
            assertEquals("PROCESSED", notification?.status)
            assertEquals(650_000L, notification?.parsedAmount)
            assertNull(notification?.dedupeKey)
            assertEquals(0L, notification?.unallocatedAmount)
            assertEquals(false, notification?.undoAvailable)
            assertNull(notification?.parseError)
            assertEquals(123_456L, notification?.processedAt)

            assertEquals(1, database.presetDao().getAllPresets().first().size)
            assertEquals(1, database.allocationDao().getAllAllocations().first().size)
            assertEquals(0L, database.mandatorySavingsLedgerDao().getBalance())
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun createVersion5Fixture(context: Context, databaseName: String) {
        context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { db ->
            listOf(
                """
                CREATE TABLE users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    monthlySalary INTEGER NOT NULL,
                    bankName TEXT NOT NULL,
                    activePresetId INTEGER,
                    createdAt INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE categories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    isSavingsPocket INTEGER NOT NULL,
                    displayOrder INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE presets (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    isDefault INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE preset_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    presetId INTEGER NOT NULL,
                    categoryId INTEGER NOT NULL,
                    percentage REAL NOT NULL,
                    FOREIGN KEY(presetId) REFERENCES presets(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(categoryId) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """,
                """
                CREATE TABLE savings_targets (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    targetAmount INTEGER NOT NULL,
                    currentAmount INTEGER NOT NULL,
                    priority TEXT NOT NULL,
                    status TEXT NOT NULL,
                    sortOrder INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    completedAt INTEGER,
                    actualPrice INTEGER
                )
                """,
                """
                CREATE TABLE salary_allocations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    month TEXT NOT NULL,
                    salaryAmount INTEGER NOT NULL,
                    presetId INTEGER,
                    deficitPaid INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    FOREIGN KEY(presetId) REFERENCES presets(id) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """,
                """
                CREATE TABLE allocation_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    allocationId INTEGER NOT NULL,
                    categoryId INTEGER NOT NULL,
                    amount INTEGER NOT NULL,
                    FOREIGN KEY(allocationId) REFERENCES salary_allocations(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(categoryId) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """,
                """
                CREATE TABLE global_deficit (
                    id INTEGER NOT NULL PRIMARY KEY,
                    amount INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE deficit_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    amount INTEGER NOT NULL,
                    type TEXT NOT NULL,
                    targetId INTEGER,
                    note TEXT,
                    createdAt INTEGER NOT NULL,
                    FOREIGN KEY(targetId) REFERENCES savings_targets(id) ON UPDATE NO ACTION ON DELETE SET NULL
                )
                """,
                """
                CREATE TABLE incoming_notifications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    rawText TEXT NOT NULL,
                    sourcePackage TEXT NOT NULL,
                    parsedAmount INTEGER,
                    parsedType TEXT,
                    status TEXT NOT NULL,
                    createdAt INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE app_notifications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    targetId INTEGER,
                    type TEXT NOT NULL,
                    title TEXT NOT NULL,
                    message TEXT NOT NULL,
                    isRead INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    FOREIGN KEY(targetId) REFERENCES savings_targets(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """,
                """
                CREATE TABLE emergency_fund (
                    id INTEGER NOT NULL PRIMARY KEY,
                    currentBalance INTEGER NOT NULL,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE emergency_fund_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    amount INTEGER NOT NULL,
                    type TEXT NOT NULL,
                    note TEXT NOT NULL,
                    createdAt INTEGER NOT NULL
                )
                """,
                """
                CREATE TABLE expenses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    categoryId INTEGER NOT NULL,
                    amount INTEGER NOT NULL,
                    note TEXT NOT NULL,
                    month TEXT NOT NULL,
                    createdAt INTEGER NOT NULL,
                    FOREIGN KEY(categoryId) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """,
                "CREATE INDEX index_preset_items_presetId ON preset_items(presetId)",
                "CREATE INDEX index_preset_items_categoryId ON preset_items(categoryId)",
                "CREATE INDEX index_salary_allocations_presetId ON salary_allocations(presetId)",
                "CREATE INDEX index_allocation_items_allocationId ON allocation_items(allocationId)",
                "CREATE INDEX index_allocation_items_categoryId ON allocation_items(categoryId)",
                "CREATE INDEX index_deficit_history_targetId ON deficit_history(targetId)",
                "CREATE INDEX index_app_notifications_targetId ON app_notifications(targetId)",
                "CREATE INDEX index_expenses_categoryId ON expenses(categoryId)",
                "CREATE INDEX index_expenses_month ON expenses(month)",
                "INSERT INTO categories(id, name, isSavingsPocket, displayOrder) VALUES (3, 'Tabungan Wajib', 1, 1)",
                "INSERT INTO presets(id, name, isDefault, createdAt) VALUES (1, 'Preset lama', 1, 100)",
                "INSERT INTO users(id, name, monthlySalary, bankName, activePresetId, createdAt) VALUES (7, 'Rina', 4500000, 'BCA', 1, 101)",
                "INSERT INTO salary_allocations(id, month, salaryAmount, presetId, deficitPaid, createdAt) VALUES (12, '2025-04', 4500000, 1, 0, 102)",
                "INSERT INTO incoming_notifications(id, rawText, sourcePackage, parsedAmount, parsedType, status, createdAt) VALUES (21, 'Ringkasan aman', 'com.bca', 650000, 'GAJI', 'PROCESSED', 123456)"
            ).forEach(db::execSQL)
            db.version = 5
        }
    }
}
