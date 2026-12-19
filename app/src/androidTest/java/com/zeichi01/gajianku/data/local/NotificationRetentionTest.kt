package com.zeichi01.gajianku.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationRetentionTest {

    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun deleteIncomingOlderThan_removesOnlyRowsBeforeCutoff() = runBlocking {
        val cutoff = 30L * 24 * 60 * 60 * 1000
        val dao = database.notificationDao()
        dao.insertIncoming(notification(createdAt = cutoff - 1, dedupeKey = "old-pending"))
        dao.insertIncoming(notification(createdAt = cutoff - 2, dedupeKey = "old-processed", status = "PROCESSED"))
        dao.insertIncoming(notification(createdAt = cutoff - 3, dedupeKey = "old-ignored", status = "IGNORED"))
        dao.insertIncoming(notification(createdAt = cutoff, dedupeKey = "boundary"))
        dao.insertIncoming(notification(createdAt = cutoff + 1, dedupeKey = "recent"))

        val deletedCount = dao.deleteIncomingOlderThan(cutoff)
        val remaining = dao.getRecentIncoming().first()

        assertEquals(3, deletedCount)
        assertEquals(listOf("boundary", "recent"), remaining.mapNotNull { it.dedupeKey }.sorted())
    }

    private fun notification(
        createdAt: Long,
        dedupeKey: String,
        status: String = "PENDING"
    ) = IncomingNotification(
        rawText = "Pemasukan tes",
        sourcePackage = "com.example.bank",
        parsedAmount = 100_000L,
        createdAt = createdAt,
        status = status,
        dedupeKey = dedupeKey
    )
}
