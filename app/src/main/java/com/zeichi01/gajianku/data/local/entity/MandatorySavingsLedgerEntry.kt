package com.zeichi01.gajianku.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tracks the part of mandatory savings that could not be assigned to an active target.
 * Entries remain auditable per income and can be reconciled when targets are added.
 */
@Entity(
    tableName = "mandatory_savings_ledger",
    indices = [Index("notificationId"), Index("createdAt")]
)
data class MandatorySavingsLedgerEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val notificationId: Long?,
    val amount: Long,
    val createdAt: Long = System.currentTimeMillis()
)
