package com.zeichi01.gajianku.data.repository

import androidx.room.withTransaction
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.AllocationItem
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.domain.SalaryAllocator
import com.zeichi01.gajianku.domain.SavingsDistributor
import kotlinx.coroutines.flow.first

class IncomeRepository(
    private val db: AppDatabase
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
                val sourceBank = bankForPackage(notification.sourcePackage)
                    ?: error("Sumber transaksi tidak didukung")
                check(sourceBank == user.bankName) {
                    "Bank transaksi tidak sesuai dengan bank pada profil"
                }

                val unallocated = when (classification) {
                    IncomeClassification.SALARY -> applySalary(amount, user.activePresetId)
                    IncomeClassification.OTHER -> applyOtherIncome(amount)
                }

                db.notificationDao().updateIncoming(
                    notification.copy(
                        parsedType = classification.storageValue,
                        status = STATUS_PROCESSED,
                        unallocatedAmount = unallocated
                    )
                )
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
        val allocationRepository = AllocationRepository(allocationDao)
        val month = allocationRepository.getCurrentMonth()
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

    private suspend fun applyOtherIncome(amount: Long): Long {
        val emergencyShare = amount / 2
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

    private fun bankForPackage(packageName: String): String? = when (packageName) {
        "com.bca", "com.android.shell" -> "BCA"
        "com.gojek.gopay" -> "GoPay"
        "id.co.bri.brimo" -> "BRI"
        "com.bankmandiri.mandiri" -> "Mandiri"
        "id.dana" -> "DANA"
        else -> null
    }

    enum class IncomeClassification(val storageValue: String) {
        SALARY("GAJI"),
        OTHER("PEMASUKAN_LAIN")
    }

    private companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_PROCESSED = "PROCESSED"
        const val STATUS_IGNORED = "IGNORED"
    }
}
