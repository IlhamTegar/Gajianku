package com.zeichi01.gajianku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.zeichi01.gajianku.data.local.entity.MandatorySavingsLedgerEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MandatorySavingsLedgerDao {

    @Insert
    suspend fun insert(entry: MandatorySavingsLedgerEntry): Long

    @Query("SELECT COALESCE(SUM(amount), 0) FROM mandatory_savings_ledger")
    fun observeBalance(): Flow<Long>

    @Query("SELECT * FROM mandatory_savings_ledger ORDER BY createdAt DESC, id DESC")
    fun observeEntries(): Flow<List<MandatorySavingsLedgerEntry>>

    @Query("SELECT * FROM mandatory_savings_ledger WHERE notificationId = :notificationId")
    suspend fun getByNotificationId(notificationId: Long): List<MandatorySavingsLedgerEntry>

    @Query("DELETE FROM mandatory_savings_ledger WHERE notificationId = :notificationId")
    suspend fun deleteByNotificationId(notificationId: Long)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM mandatory_savings_ledger")
    suspend fun getBalance(): Long

    @Query("SELECT * FROM mandatory_savings_ledger WHERE amount > 0 ORDER BY createdAt ASC, id ASC")
    suspend fun getPositiveEntries(): List<MandatorySavingsLedgerEntry>

    @Query("UPDATE mandatory_savings_ledger SET amount = :amount WHERE id = :id")
    suspend fun updateAmount(id: Long, amount: Long)

    @Query("DELETE FROM mandatory_savings_ledger WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun consumeUpTo(requestedAmount: Long): Long {
        var remaining = requestedAmount.coerceAtLeast(0L)
        val entries = getPositiveEntries()
        for (entry in entries) {
            if (remaining == 0L) break
            val consumed = minOf(entry.amount, remaining)
            val newAmount = entry.amount - consumed
            if (newAmount == 0L) {
                deleteById(entry.id)
            } else {
                updateAmount(entry.id, newAmount)
            }
            remaining -= consumed
        }
        return requestedAmount.coerceAtLeast(0L) - remaining
    }
}
