package com.zeichi01.gajianku.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.zeichi01.gajianku.data.local.entity.IncomeUndoEffect

@Dao
interface IncomeUndoEffectDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(effects: List<IncomeUndoEffect>)

    @Query("SELECT * FROM income_undo_effects WHERE notificationId = :notificationId")
    suspend fun getByNotificationId(notificationId: Long): List<IncomeUndoEffect>

    @Query("DELETE FROM income_undo_effects WHERE notificationId = :notificationId")
    suspend fun deleteByNotificationId(notificationId: Long)
}
