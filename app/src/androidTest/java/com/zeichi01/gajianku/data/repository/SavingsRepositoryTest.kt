package com.zeichi01.gajianku.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.MandatorySavingsLedgerEntry
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavingsRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: SavingsRepository

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = SavingsRepository(database)
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun cheaperPurchaseReturnsRemainderToLedgerWhenNoTargetNeedsIt() = runBlocking {
        val targetId = readyTarget(savedAmount = 100_000)

        val result = repository.markAsBought(targetId, actualPrice = 60_000)

        assertTrue(result.isSuccess)
        assertEquals(40_000L, result.getOrThrow())
        assertEquals(40_000L, database.mandatorySavingsLedgerDao().getBalance())
        val completed = database.savingsTargetDao().getById(targetId)
        assertEquals("SELESAI", completed?.status)
        assertEquals(60_000L, completed?.actualPrice)
    }

    @Test
    fun expensivePurchaseConsumesLedgerBeforeCreatingDeficit() = runBlocking {
        val targetId = readyTarget(savedAmount = 100_000)
        database.mandatorySavingsLedgerDao().insert(
            MandatorySavingsLedgerEntry(notificationId = null, amount = 50_000)
        )

        val result = repository.markAsBought(targetId, actualPrice = 130_000)

        assertTrue(result.isSuccess)
        assertEquals(-30_000L, result.getOrThrow())
        assertEquals(20_000L, database.mandatorySavingsLedgerDao().getBalance())
        assertEquals(0L, database.deficitDao().getDeficitOnce()?.amount ?: 0L)
        assertTrue(database.deficitDao().getAllHistory().first().isEmpty())
    }

    @Test
    fun expensivePurchaseRecordsOnlyUnfundedRemainderAsDeficit() = runBlocking {
        val targetId = readyTarget(savedAmount = 100_000)
        database.mandatorySavingsLedgerDao().insert(
            MandatorySavingsLedgerEntry(notificationId = null, amount = 40_000)
        )

        val result = repository.markAsBought(targetId, actualPrice = 160_000)

        assertTrue(result.isSuccess)
        assertEquals(-60_000L, result.getOrThrow())
        assertEquals(0L, database.mandatorySavingsLedgerDao().getBalance())
        assertEquals(20_000L, database.deficitDao().getDeficitOnce()?.amount)
        val history = database.deficitDao().getAllHistory().first()
        assertEquals(1, history.size)
        assertEquals(20_000L, history.single().amount)
        assertEquals(targetId, history.single().targetId)
    }

    @Test
    fun activeBalanceIncludesActiveAndReadyTargetsAcrossMonths() = runBlocking {
        database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Laptop",
                targetAmount = 2_000_000,
                currentAmount = 800_000,
                priority = "TINGGI",
                status = "AKTIF"
            )
        )
        database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Kamera",
                targetAmount = 500_000,
                currentAmount = 500_000,
                priority = "SEDANG",
                status = "SIAP_DIBELI"
            )
        )
        database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Tripod",
                targetAmount = 100_000,
                currentAmount = 100_000,
                priority = "RENDAH",
                status = "SELESAI",
                actualPrice = 90_000
            )
        )

        assertEquals(1_300_000L, repository.getActiveBalance().first())
    }

    @Test
    fun reorderingTargetsPreservesBalancesAndReadyStatus() = runBlocking {
        val firstId = database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Kamera",
                targetAmount = 500_000,
                currentAmount = 350_000,
                priority = "TINGGI",
                status = "SIAP_DIBELI",
                sortOrder = 0
            )
        )
        val secondId = database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Tas",
                targetAmount = 700_000,
                currentAmount = 125_000,
                priority = "SEDANG",
                status = "AKTIF",
                sortOrder = 1
            )
        )
        val first = database.savingsTargetDao().getById(firstId)!!
        val second = database.savingsTargetDao().getById(secondId)!!

        assertTrue(repository.reorderTargets(listOf(second.copy(sortOrder = 0), first.copy(sortOrder = 1))).isSuccess)

        assertEquals(125_000L, database.savingsTargetDao().getById(secondId)?.currentAmount)
        assertEquals("AKTIF", database.savingsTargetDao().getById(secondId)?.status)
        assertEquals(350_000L, database.savingsTargetDao().getById(firstId)?.currentAmount)
        assertEquals("SIAP_DIBELI", database.savingsTargetDao().getById(firstId)?.status)
        assertEquals(1, database.savingsTargetDao().getById(firstId)?.sortOrder)
    }

    @Test
    fun deletingActiveTargetMovesItsSavedAmountToLedger() = runBlocking {
        val targetId = database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Tablet",
                targetAmount = 900_000,
                currentAmount = 375_000,
                priority = "SEDANG",
                status = "AKTIF"
            )
        )
        val target = database.savingsTargetDao().getById(targetId)!!

        assertTrue(repository.deleteTarget(target).isSuccess)

        assertEquals(null, database.savingsTargetDao().getById(targetId))
        assertEquals(375_000L, database.mandatorySavingsLedgerDao().getBalance())
    }

    private suspend fun readyTarget(savedAmount: Long): Long =
        database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Target uji",
                targetAmount = savedAmount,
                currentAmount = savedAmount,
                priority = "TINGGI",
                status = "SIAP_DIBELI"
            )
        )
}
