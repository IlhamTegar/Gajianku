package com.zeichi01.gajianku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.zeichi01.gajianku.data.local.entity.AllocationItem
import com.zeichi01.gajianku.data.local.entity.SalaryAllocation
import kotlinx.coroutines.flow.Flow

@Dao
interface AllocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllocation(allocation: SalaryAllocation): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<AllocationItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: AllocationItem): Long

    @Query("SELECT * FROM salary_allocations ORDER BY month DESC")
    fun getAllAllocations(): Flow<List<SalaryAllocation>>

    @Query("SELECT * FROM salary_allocations WHERE month = :month LIMIT 1")
    suspend fun getAllocationByMonth(month: String): SalaryAllocation?

    @Query("DELETE FROM salary_allocations WHERE month = :month")
    suspend fun deleteAllocationByMonth(month: String)

    @Query("DELETE FROM allocation_items WHERE allocationId = :allocationId AND categoryId = :categoryId")
    suspend fun deleteItemByCategory(allocationId: Long, categoryId: Long)

    @Query("SELECT * FROM salary_allocations WHERE month = :month LIMIT 1")
    fun observeAllocationByMonth(month: String): Flow<SalaryAllocation?>

    @Query("SELECT * FROM salary_allocations WHERE id = :id")
    suspend fun getAllocationById(id: Long): SalaryAllocation?

    @Query("SELECT * FROM allocation_items WHERE allocationId = :allocationId")
    fun getItemsByAllocation(allocationId: Long): Flow<List<AllocationItem>>

    @Query("SELECT * FROM allocation_items WHERE allocationId = :allocationId")
    suspend fun getItemsByAllocationOnce(allocationId: Long): List<AllocationItem>

    @Query("SELECT * FROM allocation_items WHERE allocationId = :allocationId AND categoryId = :categoryId LIMIT 1")
    suspend fun getItemByCategory(allocationId: Long, categoryId: Long): AllocationItem?

    @Query("UPDATE allocation_items SET amount = :amount WHERE id = :id")
    suspend fun setItemAmount(id: Long, amount: Long)

    @Query("UPDATE allocation_items SET amount = :amount WHERE allocationId = :allocationId AND categoryId = :categoryId")
    suspend fun updateItemAmount(allocationId: Long, categoryId: Long, amount: Long)

    @Query("UPDATE salary_allocations SET salaryAmount = :salaryAmount, deficitPaid = :deficitPaid WHERE id = :id")
    suspend fun updateMonthlyTotals(id: Long, salaryAmount: Long, deficitPaid: Long)

    @Transaction
    suspend fun addToMonthlyAllocation(
        month: String,
        salaryAmount: Long,
        presetId: Long?,
        deficitPaid: Long,
        items: List<AllocationItem>
    ): Long {
        val current = getAllocationByMonth(month)
        val allocationId = if (current == null) {
            insertFullAllocation(
                SalaryAllocation(
                    month = month,
                    salaryAmount = salaryAmount,
                    presetId = presetId,
                    deficitPaid = deficitPaid
                ),
                items
            )
        } else {
            updateMonthlyTotals(
                id = current.id,
                salaryAmount = current.salaryAmount + salaryAmount,
                deficitPaid = current.deficitPaid + deficitPaid
            )
            items.forEach { item ->
                val existingItem = getItemByCategory(current.id, item.categoryId)
                if (existingItem == null) {
                    insertItem(item.copy(allocationId = current.id))
                } else {
                    setItemAmount(existingItem.id, existingItem.amount + item.amount)
                }
            }
            current.id
        }
        return allocationId
    }

    @Transaction
    suspend fun insertFullAllocation(
        allocation: SalaryAllocation,
        items: List<AllocationItem>
    ): Long {
        val allocationId = insertAllocation(allocation)
        insertItems(items.map { it.copy(allocationId = allocationId) })
        return allocationId
    }
}
