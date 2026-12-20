package com.zeichi01.gajianku.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "incoming_notifications",
    indices = [Index(value = ["dedupeKey"], unique = true)]
)
data class IncomingNotification(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Ringkasan yang aman untuk ditampilkan; teks mentah notifikasi tidak disimpan.
    val rawText: String,

    // Package name bank/e-wallet, misalnya "com.bca".
    val sourcePackage: String,

    // Nominal yang berhasil di-parse (null jika belum terbaca).
    val parsedAmount: Long? = null,

    // Klasifikasi yang dipilih: "GAJI" atau "PEMASUKAN_LAIN".
    val parsedType: String? = null,

    // "PENDING", "PROCESSED", atau "IGNORED".
    val status: String = "PENDING",

    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(defaultValue = "NULL")
    val dedupeKey: String? = null,

    @ColumnInfo(defaultValue = "0")
    val unallocatedAmount: Long = 0,

    @ColumnInfo(defaultValue = "0")
    val undoAvailable: Boolean = false,

    val parseError: String? = null,

    @ColumnInfo(defaultValue = "NULL")
    val processedAt: Long? = null
)
