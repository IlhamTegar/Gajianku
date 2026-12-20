package com.zeichi01.gajianku.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.DatabaseSeeder
import com.zeichi01.gajianku.data.local.entity.Expense
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.data.local.entity.User
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IncomeRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: IncomeRepository

    @Before
    fun createDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        DatabaseSeeder(database).seedIfNeeded()

        val defaultPreset = database.presetDao().getAllPresets().first().first()
        database.userDao().insert(
            User(
                name = "Test",
                monthlySalary = 0,
                bankName = "BCA",
                activePresetId = defaultPreset.id
            )
        )
        repository = IncomeRepository(database)
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun correctingParserFailureReturnsItToPendingWithoutApplyingBalance() = runBlocking {
        val notificationId = database.notificationDao().insertIncoming(
            IncomingNotification(
                rawText = "Pemasukan terdeteksi dari BCA",
                sourcePackage = "com.bca",
                status = "PARSE_FAILED",
                parseError = "Nominal tidak terbaca"
            )
        )

        assertTrue(repository.correctParserFailure(notificationId, 250_000).isSuccess)

        val corrected = database.notificationDao().getIncomingById(notificationId)
        assertEquals("PENDING", corrected?.status)
        assertEquals(250_000L, corrected?.parsedAmount)
        assertEquals(null, corrected?.parseError)
        assertEquals(0L, database.userDao().getUserOnce()?.monthlySalary)
    }

    @Test
    fun manualIncome_isSavedPendingAndCanBeApplied() = runBlocking {
        val notificationId = repository.addManualIncome(500_000).getOrThrow()
        val candidate = database.notificationDao().getIncomingById(notificationId)

        assertEquals("PENDING", candidate?.status)
        assertEquals(500_000L, candidate?.parsedAmount)
        assertEquals("manual", candidate?.sourcePackage)
        database.notificationDao().updateIncoming(candidate!!.copy(createdAt = 0L))
        assertTrue(
            repository.applyIncome(
                notificationId,
                IncomeRepository.IncomeClassification.OTHER
            ).isSuccess
        )
        val processed = database.notificationDao().getIncomingById(notificationId)
        assertEquals("PROCESSED", processed?.status)
        assertTrue(processed?.processedAt != null)
        assertEquals(
            500_000L,
            database.notificationDao()
                .observeProcessedIncome(processed!!.processedAt!!, Long.MAX_VALUE)
                .first()
        )
    }

    @Test
    fun manualIncome_rejectsZeroAndNegativeAmounts() = runBlocking {
        assertTrue(repository.addManualIncome(0).isFailure)
        assertTrue(repository.addManualIncome(-1).isFailure)
        assertTrue(database.notificationDao().getRecentIncoming().first().isEmpty())
    }

    @Test
    fun insertIncoming_ignoresDuplicateDedupeKey() = runBlocking {
        val firstId = database.notificationDao().insertIncoming(incoming("same-key"))
        val duplicateId = database.notificationDao().insertIncoming(incoming("same-key"))

        assertTrue(firstId > 0)
        assertEquals(-1L, duplicateId)
        assertEquals(1, database.notificationDao().getRecentIncoming().first().size)
    }

    @Test
    fun applyingMultipleSalaries_addsThemToOneMonthlyAllocation() = runBlocking {
        val firstId = database.notificationDao().insertIncoming(incoming("salary-1", amount = 1_000_000))
        val secondId = database.notificationDao().insertIncoming(incoming("salary-2", amount = 2_000_000))

        assertTrue(repository.applyIncome(firstId, IncomeRepository.IncomeClassification.SALARY).isSuccess)
        assertTrue(repository.applyIncome(secondId, IncomeRepository.IncomeClassification.SALARY).isSuccess)

        val allocations = database.allocationDao().getAllAllocations().first()
        assertEquals(1, allocations.size)
        assertEquals(3_000_000L, allocations.single().salaryAmount)
        assertEquals(
            3_000_000L,
            database.allocationDao().getItemsByAllocationOnce(allocations.single().id).sumOf { it.amount }
        )
        assertEquals(3_000_000L, database.userDao().getUserOnce()?.monthlySalary)
    }

    @Test
    fun undoIncome_restoresMonthlyBalancesAndReturnsNotificationToPending() = runBlocking {
        val notificationId = database.notificationDao().insertIncoming(incoming("undo"))

        assertTrue(
            repository.applyIncome(
                notificationId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )
        assertTrue(repository.undoIncome(notificationId).isSuccess)

        assertTrue(database.allocationDao().getAllAllocations().first().isEmpty())
        assertEquals(0L, database.userDao().getUserOnce()?.monthlySalary)
        assertEquals(0L, database.emergencyFundDao().getFundOnce()?.currentBalance)
        val returnedToReview = database.notificationDao().getIncomingById(notificationId)
        assertEquals("PENDING", returnedToReview?.status)
        assertEquals(null, returnedToReview?.processedAt)
        assertTrue(database.incomeUndoEffectDao().getByNotificationId(notificationId).isEmpty())
    }

    @Test
    fun undoIncome_refusesProcessedRowsWithoutStoredEffects() = runBlocking {
        val notificationId = database.notificationDao().insertIncoming(
            incoming("legacy-processed").copy(
                status = "PROCESSED",
                parsedType = "GAJI"
            )
        )

        val result = repository.undoIncome(notificationId)

        assertTrue(result.isFailure)
        assertEquals("PROCESSED", database.notificationDao().getIncomingById(notificationId)?.status)
    }

    @Test
    fun undoIncome_refusesWhenAffectedBalanceChangedAfterApplication() = runBlocking {
        val notificationId = database.notificationDao().insertIncoming(incoming("undo-conflict"))
        assertTrue(
            repository.applyIncome(
                notificationId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )
        database.emergencyFundDao().addFunds(1, "Perubahan setelah pemasukan")

        val result = repository.undoIncome(notificationId)

        assertTrue(result.isFailure)
        assertEquals("PROCESSED", database.notificationDao().getIncomingById(notificationId)?.status)
        assertEquals(100_001L, database.emergencyFundDao().getFundOnce()?.currentBalance)
        assertEquals(1_000_000L, database.userDao().getUserOnce()?.monthlySalary)
    }

    @Test
    fun salaryUsesActivePresetForNewMonthAndKeepsExistingMonthlyPreset() = runBlocking {
        val presets = database.presetDao().getAllPresets().first()
        val originalPreset = presets.first()
        val selectedPreset = presets.last()
        val user = database.userDao().getUserOnce()!!
        database.userDao().update(user.copy(activePresetId = selectedPreset.id))

        val firstId = database.notificationDao().insertIncoming(incoming("preset-first"))
        assertTrue(
            repository.applyIncome(
                firstId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )
        val firstAllocation = database.allocationDao().getAllAllocations().first().single()
        assertEquals(selectedPreset.id, firstAllocation.presetId)

        val updatedUser = database.userDao().getUserOnce()!!
        database.userDao().update(updatedUser.copy(activePresetId = originalPreset.id))
        val secondId = database.notificationDao().insertIncoming(incoming("preset-second"))
        assertTrue(
            repository.applyIncome(
                secondId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )

        val monthlyAllocation = database.allocationDao().getAllAllocations().first().single()
        assertEquals(selectedPreset.id, monthlyAllocation.presetId)
        assertEquals(2_000_000L, monthlyAllocation.salaryAmount)
    }

    @Test
    fun applyIncomeStoresTheSelectedSalaryOrOtherClassification() = runBlocking {
        val salaryId = database.notificationDao().insertIncoming(incoming("classification-salary"))
        val otherId = database.notificationDao().insertIncoming(incoming("classification-other"))

        assertTrue(
            repository.applyIncome(
                salaryId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )
        assertTrue(
            repository.applyIncome(
                otherId,
                IncomeRepository.IncomeClassification.OTHER
            ).isSuccess
        )

        assertEquals("GAJI", database.notificationDao().getIncomingById(salaryId)?.parsedType)
        assertEquals(
            "PEMASUKAN_LAIN",
            database.notificationDao().getIncomingById(otherId)?.parsedType
        )
        assertEquals(
            1_000_000L,
            database.allocationDao().getAllAllocations().first().single().salaryAmount
        )
    }

    @Test
    fun salariesAtMonthBoundaryCreateSeparateAllocationsWithCurrentPreset() = runBlocking {
        val presets = database.presetDao().getAllPresets().first()
        val decemberPreset = presets.first()
        val januaryPreset = presets.last()
        val user = database.userDao().getUserOnce()!!
        database.userDao().update(user.copy(activePresetId = decemberPreset.id))

        val decemberRepository = IncomeRepository(database) { "2026-12" }
        val decemberId = database.notificationDao().insertIncoming(incoming("boundary-december"))
        assertTrue(
            decemberRepository.applyIncome(
                decemberId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )

        val updatedUser = database.userDao().getUserOnce()!!
        database.userDao().update(updatedUser.copy(activePresetId = januaryPreset.id))
        val januaryRepository = IncomeRepository(database) { "2027-01" }
        val januaryId = database.notificationDao().insertIncoming(incoming("boundary-january"))
        assertTrue(
            januaryRepository.applyIncome(
                januaryId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )

        val allocations = database.allocationDao().getAllAllocations().first().associateBy { it.month }
        assertEquals(decemberPreset.id, allocations["2026-12"]?.presetId)
        assertEquals(januaryPreset.id, allocations["2027-01"]?.presetId)
        assertEquals(1_000_000L, allocations["2026-12"]?.salaryAmount)
        assertEquals(1_000_000L, allocations["2027-01"]?.salaryAmount)
    }

    @Test
    fun otherIncome_usesConfiguredEmergencyShare() = runBlocking {
        val user = database.userDao().getUserOnce()!!
        database.userDao().update(user.copy(otherIncomeEmergencyPercent = 30))
        val targetId = database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Laptop",
                targetAmount = 2_000_000,
                priority = "TINGGI"
            )
        )
        val notificationId = database.notificationDao().insertIncoming(incoming("configured-share"))

        assertTrue(
            repository.applyIncome(
                notificationId,
                IncomeRepository.IncomeClassification.OTHER
            ).isSuccess
        )

        assertEquals(300_000L, database.emergencyFundDao().getFundOnce()?.currentBalance)
        assertEquals(700_000L, database.savingsTargetDao().getById(targetId)?.currentAmount)
    }

    @Test
    fun undoOtherIncome_restoresEmergencyFundAndTarget() = runBlocking {
        val targetId = database.savingsTargetDao().insert(
            SavingsTarget(
                name = "Laptop",
                targetAmount = 2_000_000,
                priority = "TINGGI"
            )
        )
        val notificationId = database.notificationDao().insertIncoming(incoming("other-undo"))

        assertTrue(
            repository.applyIncome(
                notificationId,
                IncomeRepository.IncomeClassification.OTHER
            ).isSuccess
        )
        assertEquals(500_000L, database.emergencyFundDao().getFundOnce()?.currentBalance)
        assertEquals(500_000L, database.savingsTargetDao().getById(targetId)?.currentAmount)

        assertTrue(repository.undoIncome(notificationId).isSuccess)
        assertEquals(0L, database.emergencyFundDao().getFundOnce()?.currentBalance)
        assertEquals(0L, database.savingsTargetDao().getById(targetId)?.currentAmount)
        assertEquals("PENDING", database.notificationDao().getIncomingById(notificationId)?.status)
    }

    @Test
    fun undoIncome_refusesWhenExpensesChangedAfterSalaryAllocation() = runBlocking {
        val notificationId = database.notificationDao().insertIncoming(incoming("expense-conflict"))
        assertTrue(
            repository.applyIncome(
                notificationId,
                IncomeRepository.IncomeClassification.SALARY
            ).isSuccess
        )
        val allocation = database.allocationDao().getAllAllocations().first().single()
        val category = database.categoryDao().getAll().first().first()
        database.expenseDao().insert(
            Expense(
                categoryId = category.id,
                amount = 1,
                note = "Pengeluaran setelah alokasi",
                month = allocation.month
            )
        )

        val result = repository.undoIncome(notificationId)

        assertTrue(result.isFailure)
        assertEquals("PROCESSED", database.notificationDao().getIncomingById(notificationId)?.status)
    }

    @Test
    fun applyIncome_failureAtFinalInboxUpdate_rollsBackBalanceChanges() = runBlocking {
        val notificationId = database.notificationDao().insertIncoming(incoming("rollback"))

        database.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER fail_processed_notification
            BEFORE UPDATE OF status ON incoming_notifications
            WHEN NEW.status = 'PROCESSED'
            BEGIN
                SELECT RAISE(ABORT, 'forced test failure');
            END
            """.trimIndent()
        )

        val result = repository.applyIncome(
            notificationId,
            IncomeRepository.IncomeClassification.SALARY
        )

        assertTrue(result.isFailure)
        assertTrue(database.allocationDao().getAllAllocations().first().isEmpty())
        assertEquals(0L, database.userDao().getUserOnce()?.monthlySalary)
        assertEquals(0L, database.emergencyFundDao().getFundOnce()?.currentBalance)
        assertEquals("PENDING", database.notificationDao().getIncomingById(notificationId)?.status)
    }

    @Test
    fun processedIncomeSummaryCountsOnlyProcessedRowsInsideMonthBounds() = runBlocking {
        database.notificationDao().insertIncoming(
            incoming("summary-processed", amount = 125_000).copy(
                status = "PROCESSED",
                createdAt = 1_000,
                processedAt = 1_000
            )
        )
        database.notificationDao().insertIncoming(
            incoming("summary-pending", amount = 300_000).copy(
                status = "PENDING",
                createdAt = 2_000,
                processedAt = null
            )
        )
        database.notificationDao().insertIncoming(
            incoming("summary-next-month", amount = 450_000).copy(
                status = "PROCESSED",
                createdAt = 3_000,
                processedAt = 3_000
            )
        )

        val total = database.notificationDao()
            .observeProcessedIncome(startInclusive = 1_000, endExclusive = 3_000)
            .first()

        assertEquals(125_000L, total)
    }

    private fun incoming(
        dedupeKey: String,
        amount: Long = 1_000_000
    ) = IncomingNotification(
        rawText = "Pemasukan tes",
        sourcePackage = "com.bca",
        parsedAmount = amount,
        dedupeKey = dedupeKey
    )
}
