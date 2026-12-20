package com.zeichi01.gajianku.data.repository

import androidx.room.withTransaction
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.MandatorySavingsLedgerEntry
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavingsRepository(
    private val db: AppDatabase
) {
    private val targetDao get() = db.savingsTargetDao()

    fun getActiveTargets(): Flow<List<SavingsTarget>> = targetDao.getActiveTargets()

    fun getActiveBalance(): Flow<Long> = getActiveTargets()
        .map { targets -> targets.sumOf { it.currentAmount } }

    fun getReadyTargets(): Flow<List<SavingsTarget>> = targetDao.getReadyTargets()

    fun getCompletedTargets(): Flow<List<SavingsTarget>> = targetDao.getCompletedTargets()

    fun getAllTargets(): Flow<List<SavingsTarget>> = targetDao.getAllTargets()

    suspend fun getTargetById(id: Long): SavingsTarget? = targetDao.getById(id)

    suspend fun getAllActiveOnce(): List<SavingsTarget> = targetDao.getAllActiveOnce()

    /**
     * Tambah target baru.
     */
    suspend fun addTarget(
        name: String,
        targetAmount: Long,
        priority: String
    ): Result<Long> {
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama target tidak boleh kosong"))
        }
        if (targetAmount <= 0) {
            return Result.failure(IllegalArgumentException("Target dana harus lebih dari 0"))
        }
        if (priority !in listOf("TINGGI", "SEDANG", "RENDAH")) {
            return Result.failure(IllegalArgumentException("Prioritas tidak valid"))
        }

        return try {
            // Cari sortOrder tertinggi di level prioritas yang sama
            val samePriority = targetDao.getActiveByPriority(priority)
            val maxSortOrder = samePriority.maxOfOrNull { it.sortOrder } ?: 0

            val id = targetDao.insert(
                SavingsTarget(
                    name = name,
                    targetAmount = targetAmount,
                    currentAmount = 0,
                    priority = priority,
                    status = "AKTIF",
                    sortOrder = maxSortOrder + 1
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update target yang sudah ada.
     */
    suspend fun updateTarget(target: SavingsTarget): Result<Unit> {
        if (target.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama target tidak boleh kosong"))
        }
        if (target.targetAmount <= 0) {
            return Result.failure(IllegalArgumentException("Target dana harus lebih dari 0"))
        }
        return try {
            targetDao.update(target)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Hapus target.
     */
    suspend fun deleteTarget(target: SavingsTarget): Result<Unit> = runCatching {
        db.withTransaction {
            val current = targetDao.getById(target.id) ?: error("Target tidak ditemukan")
            if (current.currentAmount > 0 && current.status != "SELESAI") {
                db.mandatorySavingsLedgerDao().insert(
                    MandatorySavingsLedgerEntry(
                        notificationId = null,
                        amount = current.currentAmount
                    )
                )
            }
            targetDao.delete(current)
        }
    }

    suspend fun reorderTargets(reorderedTargets: List<SavingsTarget>): Result<Unit> = runCatching {
        require(reorderedTargets.map { it.id }.distinct().size == reorderedTargets.size) {
            "Daftar target mengandung ID duplikat"
        }
        db.withTransaction {
            reorderedTargets.forEach { reordered ->
                val current = targetDao.getById(reordered.id)
                    ?: error("Target tidak ditemukan")
                check(current.status != "SELESAI") {
                    "Target yang sudah dibeli tidak dapat diurutkan"
                }
                targetDao.update(current.copy(sortOrder = reordered.sortOrder))
            }
        }
    }

    /**
     * Tambah dana ke target. Kalau sudah penuh, ubah status ke SIAP_DIBELI.
     */
    suspend fun addFunds(targetId: Long, amount: Long): Result<Unit> {
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Jumlah harus lebih dari 0"))
        }
        return try {
            val target = targetDao.getById(targetId)
                ?: return Result.failure(IllegalArgumentException("Target tidak ditemukan"))

            val newAmount = target.currentAmount + amount
            targetDao.updateAmount(targetId, newAmount)

            // Cek apakah sudah penuh
            if (newAmount >= target.targetAmount && target.status == "AKTIF") {
                targetDao.updateStatus(targetId, "SIAP_DIBELI")
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Tandai target sudah dibeli.
     * Return: selisih (positif = lebih murah, negatif = lebih mahal / minus)
     */
    suspend fun markAsBought(targetId: Long, actualPrice: Long): Result<Long> = runCatching {
        require(actualPrice > 0) { "Harga aktual harus lebih dari nol" }
        db.withTransaction {
            val target = targetDao.getById(targetId)
                ?: error("Target tidak ditemukan")
            check(target.status == "SIAP_DIBELI") {
                "Hanya target siap dibeli yang dapat diselesaikan"
            }

            val now = System.currentTimeMillis()
            val diff = target.currentAmount - actualPrice
            targetDao.markAsCompleted(targetId, now, actualPrice)

            if (diff > 0) {
                val activeTargets = targetDao.getAllActiveOnce()
                val distribution = com.zeichi01.gajianku.domain.SavingsDistributor
                    .distribute(diff, activeTargets)
                distribution.allocations.forEach { (id, amount) ->
                    val current = activeTargets.firstOrNull { it.id == id } ?: return@forEach
                    val updatedAmount = current.currentAmount + amount
                    targetDao.updateAmount(id, updatedAmount)
                    if (updatedAmount >= current.targetAmount && current.status == "AKTIF") {
                        targetDao.updateStatus(id, "SIAP_DIBELI")
                    }
                }
                if (distribution.remaining > 0) {
                    db.mandatorySavingsLedgerDao().insert(
                        MandatorySavingsLedgerEntry(
                            notificationId = null,
                            amount = distribution.remaining,
                            createdAt = now
                        )
                    )
                }
            } else if (diff < 0) {
                val shortfall = -diff
                val paidFromLedger = db.mandatorySavingsLedgerDao().consumeUpTo(shortfall)
                val deficitAmount = shortfall - paidFromLedger
                if (deficitAmount > 0) {
                    db.deficitDao().addDeficit(
                        amount = deficitAmount,
                        targetId = target.id,
                        note = "Selisih harga ${target.name}"
                    )
                }
            }

            diff
        }
    }
}