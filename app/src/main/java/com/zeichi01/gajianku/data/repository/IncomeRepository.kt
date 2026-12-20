package com.zeichi01.gajianku.data.repository

import androidx.room.withTransaction
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.AllocationItem
import com.zeichi01.gajianku.data.local.entity.IncomeUndoEffect
import com.zeichi01.gajianku.data.local.entity.MandatorySavingsLedgerEntry
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.domain.SalaryAllocator
import com.zeichi01.gajianku.domain.SavingsDistributor
import com.zeichi01.gajianku.domain.SupportedBanks
import kotlinx.coroutines.flow.first
import java.util.UUID

class IncomeRepository(
    private val db: AppDatabase,
    private val currentMonthProvider: () -> String = {
        AllocationRepository(db.allocationDao()).getCurrentMonth()
    }
) {
    suspend fun applyIncome(notificationId: Long, classification: IncomeClassification): Result<Unit> =
        runCatching {
            db.withTransaction {
                val notification = db.notificationDao().getIncomingById(notificationId)
                    ?: error("Transaksi tidak ditemukan")
                check(notification.status == STATUS_PENDING) {
                    "Transaksi ini sudah diproses"
                }
                val amount = notification.parsedAmount
                    ?.takeIf { it > 0 }
                    ?: error("Nominal transaksi tidak valid")
                val user = db.userDao().getUserOnce()
                    ?: error("Profil pengguna belum tersedia")
                val sourceBank = if (notification.sourcePackage == MANUAL_SOURCE_PACKAGE) {
                    user.bankName
                } else {
                    bankForPackage(notification.sourcePackage)
                        ?: error("Sumber transaksi tidak didukung")
                }
                check(sourceBank == user.bankName) {
                    "Bank transaksi tidak sesuai dengan bank pada profil"
                }

                val beforeState = captureFinancialState()
                val unallocated = when (classification) {
                    IncomeClassification.SALARY -> applySalary(amount, user.activePresetId)
                    IncomeClassification.OTHER -> applyOtherIncome(amount, user.otherIncomeEmergencyPercent)
                }
                if (unallocated > 0) {
                    db.mandatorySavingsLedgerDao().insert(
                        MandatorySavingsLedgerEntry(
                            notificationId = notificationId,
                            amount = unallocated,
                            createdAt = notification.createdAt
                        )
                    )
                }
                val afterState = captureFinancialState()
                val changedFields = (beforeState.keys + afterState.keys)
                    .filter { beforeState[it] != afterState[it] }
                    .toSet()
                val expenseGuards = changedFields.mapNotNull { fieldKey ->
                    if (!fieldKey.startsWith("allocationItem:")) return@mapNotNull null
                    val parts = fieldKey.split(":")
                    "expense:${parts[1]}:${parts[2]}:total"
                        .takeIf { it in afterState }
                }
                val effects = (changedFields + expenseGuards)
                    .map { fieldKey ->
                        IncomeUndoEffect(
                            notificationId = notificationId,
                            fieldKey = fieldKey,
                            beforeValue = beforeState[fieldKey],
                            afterValue = afterState[fieldKey]
                        )
                    }

                db.notificationDao().updateIncoming(
                    notification.copy(
                        parsedType = classification.storageValue,
                        status = STATUS_PROCESSED,
                        processedAt = System.currentTimeMillis(),
                        unallocatedAmount = unallocated,
                        undoAvailable = effects.isNotEmpty()
                    )
                )
                if (effects.isNotEmpty()) {
                    db.incomeUndoEffectDao().insertAll(effects)
                }
            }
        }

    suspend fun correctParserFailure(notificationId: Long, amount: Long): Result<Unit> = runCatching {
        require(amount > 0) { "Nominal pemasukan harus lebih dari nol" }
        db.withTransaction {
            val notification = db.notificationDao().getIncomingById(notificationId)
                ?: error("Notifikasi tidak ditemukan")
            check(notification.status == STATUS_PARSE_FAILED) {
                "Notifikasi ini tidak menunggu koreksi nominal"
            }
            db.notificationDao().updateIncoming(
                notification.copy(
                    parsedAmount = amount,
                    status = STATUS_PENDING,
                    parseError = null
                )
            )
        }
    }

    suspend fun addManualIncome(amount: Long): Result<Long> = runCatching {
        require(amount > 0) { "Nominal pemasukan harus lebih dari nol" }
        db.notificationDao().insertIncoming(
            IncomingNotification(
                rawText = "Pemasukan manual",
                sourcePackage = MANUAL_SOURCE_PACKAGE,
                parsedAmount = amount,
                dedupeKey = "manual:${UUID.randomUUID()}"
            )
        ).also { id ->
            check(id > 0) { "Pemasukan manual gagal disimpan" }
        }
    }

    suspend fun undoIncome(notificationId: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val notification = db.notificationDao().getIncomingById(notificationId)
                ?: error("Transaksi tidak ditemukan")
            check(notification.status == STATUS_PROCESSED) {
                "Hanya pemasukan yang sudah diterapkan yang dapat dibatalkan"
            }

            check(notification.undoAvailable) {
                "Detail perubahan transaksi ini tidak tersedia untuk dibatalkan"
            }
            val effects = db.incomeUndoEffectDao().getByNotificationId(notificationId)
            check(effects.isNotEmpty()) {
                "Detail perubahan transaksi ini tidak tersedia untuk dibatalkan"
            }
            val currentState = captureFinancialState()
            effects.forEach { effect ->
                check(currentState[effect.fieldKey] == effect.afterValue) {
                    "Saldo terkait sudah berubah. Pemasukan ini tidak dapat dibatalkan dengan aman."
                }
            }

            restoreEffects(effects)
            db.mandatorySavingsLedgerDao().deleteByNotificationId(notificationId)
            db.incomeUndoEffectDao().deleteByNotificationId(notificationId)
            db.notificationDao().updateIncoming(
                notification.copy(
                    parsedType = null,
                    status = STATUS_PENDING,
                    processedAt = null,
                    unallocatedAmount = 0,
                    undoAvailable = false
                )
            )
        }
    }

    private suspend fun captureFinancialState(): Map<String, String> {
        val state = mutableMapOf<String, String>()
        db.userDao().getUserOnce()?.let { user ->
            state["user:${user.id}:monthlySalary"] = user.monthlySalary.toString()
        }

        val allocations = db.allocationDao().getAllAllocations().first()
        allocations.forEach { allocation ->
            val prefix = "allocation:${allocation.month}"
            state["$prefix:id"] = allocation.id.toString()
            state["$prefix:salaryAmount"] = allocation.salaryAmount.toString()
            state["$prefix:deficitPaid"] = allocation.deficitPaid.toString()
            db.allocationDao().getItemsByAllocationOnce(allocation.id).forEach { item ->
                state["allocationItem:${allocation.month}:${item.categoryId}"] = item.amount.toString()
            }
            val expenseTotals = db.expenseDao().getExpensesByMonth(allocation.month).first()
                .groupBy { it.categoryId }
                .mapValues { (_, expenses) -> expenses.sumOf { it.amount } }
            db.categoryDao().getAll().first().forEach { category ->
                state["expense:${allocation.month}:${category.id}:total"] =
                    (expenseTotals[category.id] ?: 0L).toString()
            }
        }

        state["mandatorySavingsLedger:balance"] = db.mandatorySavingsLedgerDao().getBalance().toString()
        db.emergencyFundDao().getFundOnce()?.let { state["emergency:1:balance"] = it.currentBalance.toString() }
        db.deficitDao().getDeficitOnce()?.let { state["deficit:1:amount"] = it.amount.toString() }
        db.savingsTargetDao().getAllTargets().first().forEach { target ->
            state["target:${target.id}:currentAmount"] = target.currentAmount.toString()
            state["target:${target.id}:status"] = target.status
        }
        return state
    }

    private suspend fun restoreEffects(effects: List<IncomeUndoEffect>) {
        val targets = effects.filter { it.fieldKey.startsWith("target:") }
            .groupBy { it.fieldKey.split(":")[1] }
        targets.forEach { (idText, targetEffects) ->
            val id = idText.toLong()
            val current = db.savingsTargetDao().getById(id) ?: error("Target sudah tidak tersedia")
            val beforeAmount = targetEffects.firstOrNull { it.fieldKey.endsWith(":currentAmount") }
                ?.beforeValue?.toLong() ?: current.currentAmount
            val beforeStatus = targetEffects.firstOrNull { it.fieldKey.endsWith(":status") }
                ?.beforeValue ?: current.status
            db.savingsTargetDao().restoreBalanceAndStatus(id, beforeAmount, beforeStatus)
        }

        effects.filter { it.fieldKey.startsWith("user:") }.forEach { effect ->
            val user = db.userDao().getUserOnce() ?: error("Profil pengguna tidak tersedia")
            db.userDao().update(user.copy(monthlySalary = effect.beforeValue?.toLong() ?: 0L))
        }

        effects.filter { it.fieldKey == "emergency:1:balance" }.forEach { effect ->
            val before = effect.beforeValue?.toLong() ?: 0L
            val after = effect.afterValue?.toLong() ?: 0L
            val delta = before - after
            if (delta > 0) {
                db.emergencyFundDao().addFunds(delta, "Pembatalan pemasukan inbox")
            } else if (delta < 0) {
                check(db.emergencyFundDao().useFunds(-delta, "Pembatalan pemasukan inbox")) {
                    "Saldo Dana Darurat sudah berubah"
                }
            }
        }

        effects.filter { it.fieldKey == "deficit:1:amount" }.forEach { effect ->
            val before = effect.beforeValue?.toLong() ?: 0L
            val after = effect.afterValue?.toLong() ?: 0L
            val delta = before - after
            if (delta > 0) {
                db.deficitDao().addDeficit(delta, targetId = null, note = "Pembatalan pemasukan inbox")
            } else if (delta < 0) {
                db.deficitDao().payDeficit(-delta)
            }
        }

        val allocationMonths = effects.filter { it.fieldKey.startsWith("allocation:") }
            .map { it.fieldKey.split(":")[1] }
            .toSet()
        allocationMonths.forEach { month ->
            val prefix = "allocation:$month"
            val allocationIdEffect = effects.firstOrNull { it.fieldKey == "$prefix:id" }
            if (allocationIdEffect?.beforeValue == null) {
                db.allocationDao().deleteAllocationByMonth(month)
            } else {
                val allocation = db.allocationDao().getAllocationByMonth(month)
                    ?: error("Alokasi bulanan sudah tidak tersedia")
                val salary = effects.firstOrNull { it.fieldKey == "$prefix:salaryAmount" }
                    ?.beforeValue?.toLong() ?: allocation.salaryAmount
                val deficitPaid = effects.firstOrNull { it.fieldKey == "$prefix:deficitPaid" }
                    ?.beforeValue?.toLong() ?: allocation.deficitPaid
                db.allocationDao().updateMonthlyTotals(allocation.id, salary, deficitPaid)
            }
        }

        effects.filter { it.fieldKey.startsWith("allocationItem:") }.forEach { effect ->
            val parts = effect.fieldKey.split(":")
            val month = parts[1]
            val categoryId = parts[2].toLong()
            val allocation = db.allocationDao().getAllocationByMonth(month) ?: return@forEach
            val before = effect.beforeValue
            if (before == null) {
                db.allocationDao().deleteItemByCategory(allocation.id, categoryId)
            } else {
                db.allocationDao().updateItemAmount(allocation.id, categoryId, before.toLong())
            }
        }
    }

    suspend fun ignoreIncome(notificationId: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val notification = db.notificationDao().getIncomingById(notificationId)
                ?: error("Transaksi tidak ditemukan")
            check(notification.status == STATUS_PENDING) { "Transaksi ini sudah diproses" }
            db.notificationDao().updateIncoming(
                notification.copy(status = STATUS_IGNORED, parsedType = "DIABAIKAN")
            )
        }
    }

    private suspend fun applySalary(
        amount: Long,
        activePresetId: Long?
    ): Long {
        val presetDao = db.presetDao()
        val allocationDao = db.allocationDao()
        val month = currentMonthProvider()
        val existingAllocation = allocationDao.getAllocationByMonth(month)
        val presets = presetDao.getAllPresets().first()
        val presetId = existingAllocation?.presetId
            ?: activePresetId?.takeIf { selectedId -> presets.any { it.id == selectedId } }
            ?: presets.firstOrNull { it.isDefault }?.id
            ?: presets.firstOrNull()?.id
            ?: error("Belum ada preset alokasi")

        val presetItems = presetDao.getItemsByPresetOnce(presetId)
        val categories = db.categoryDao().getAll().first()
        val currentDeficit = db.deficitDao().getDeficitOnce()?.amount ?: 0L
        val allocation = SalaryAllocator.allocate(
            salary = amount,
            presetItems = presetItems,
            categories = categories,
            currentDeficit = currentDeficit
        )

        if (allocation.deficitPaid > 0) {
            db.deficitDao().payDeficit(allocation.deficitPaid)
        }

        val items = allocation.items.map { item ->
            AllocationItem(
                allocationId = 0,
                categoryId = item.categoryId,
                amount = item.amount
            )
        }
        allocationDao.addToMonthlyAllocation(
            month = month,
            salaryAmount = amount,
            presetId = presetId,
            deficitPaid = allocation.deficitPaid,
            items = items
        )

        val totalSalary = (existingAllocation?.salaryAmount ?: 0L) + amount
        db.userDao().update(
            (db.userDao().getUserOnce() ?: error("Profil pengguna belum tersedia"))
                .copy(monthlySalary = totalSalary)
        )

        if (allocation.savingsDaruratAmount > 0) {
            db.emergencyFundDao().addFunds(
                allocation.savingsDaruratAmount,
                "Alokasi gaji bulan $month"
            )
        }

        val mandatorySavings = allocation.savingsWajibAmount
        if (mandatorySavings <= 0) return 0L

        val activeTargets = db.savingsTargetDao().getActiveTargets().first()
        val distribution = SavingsDistributor.distribute(mandatorySavings, activeTargets)
        updateTargets(activeTargets, distribution.allocations)
        return distribution.remaining
    }

    private suspend fun applyOtherIncome(amount: Long, emergencyPercent: Int): Long {
        val emergencyShare = amount / 100 * emergencyPercent + amount % 100 * emergencyPercent / 100
        val mandatoryShare = amount - emergencyShare

        if (emergencyShare > 0) {
            db.emergencyFundDao().addFunds(
                emergencyShare,
                "Pemasukan lain dari inbox"
            )
        }

        if (mandatoryShare <= 0) return 0L
        val activeTargets = db.savingsTargetDao().getActiveTargets().first()
        val distribution = SavingsDistributor.distribute(mandatoryShare, activeTargets)
        updateTargets(activeTargets, distribution.allocations)
        return distribution.remaining
    }

    private suspend fun updateTargets(
        targets: List<SavingsTarget>,
        allocations: Map<Long, Long>
    ) {
        allocations.forEach { (targetId, amount) ->
            if (amount <= 0) return@forEach
            val target = targets.firstOrNull { it.id == targetId } ?: return@forEach
            val newAmount = target.currentAmount + amount
            db.savingsTargetDao().updateAmount(targetId, newAmount)
            if (newAmount >= target.targetAmount && target.status == "AKTIF") {
                db.savingsTargetDao().updateStatus(targetId, "SIAP_DIBELI")
            }
        }
    }

    private fun bankForPackage(packageName: String): String? =
        SupportedBanks.displayNameForPackage(packageName)

    enum class IncomeClassification(val storageValue: String) {
        SALARY("GAJI"),
        OTHER("PEMASUKAN_LAIN")
    }

    private companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_PROCESSED = "PROCESSED"
        const val STATUS_IGNORED = "IGNORED"
        const val STATUS_PARSE_FAILED = "PARSE_FAILED"
        const val MANUAL_SOURCE_PACKAGE = "manual"
    }
}
