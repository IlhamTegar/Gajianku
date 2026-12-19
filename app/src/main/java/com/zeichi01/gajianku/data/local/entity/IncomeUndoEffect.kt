package com.zeichi01.gajianku.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "income_undo_effects",
    primaryKeys = ["notificationId", "fieldKey"],
    foreignKeys = [
        ForeignKey(
            entity = IncomingNotification::class,
            parentColumns = ["id"],
            childColumns = ["notificationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("notificationId")]
)
data class IncomeUndoEffect(
    val notificationId: Long,
    val fieldKey: String,
    val beforeValue: String?,
    val afterValue: String?
)
