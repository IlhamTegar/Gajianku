package com.zeichi01.gajianku.notification

import android.app.NotificationManager
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderReceiverInstrumentedTest {
    @Test
    fun enabledReminderPostsSummaryNotification() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        val notificationId = 2081

        assertTrue("Notifications must be enabled for this end-to-end check", notificationManager.areNotificationsEnabled())
        ReminderScheduler.setEnabled(context, enabled = true)
        try {
            context.sendBroadcast(Intent(context, ReminderReceiver::class.java))

            val deadline = System.currentTimeMillis() + 5_000
            var posted = false
            while ((System.currentTimeMillis() < deadline) && !posted) {
                posted = notificationManager.activeNotifications.any { it.id == notificationId }
                if (!posted) Thread.sleep(100)
            }

            assertNotNull(
                "The receiver should create its notification channel",
                notificationManager.getNotificationChannel("daily_financial_summary"),
            )
            assertTrue("The reminder receiver should post the daily summary", posted)
        } finally {
            notificationManager.cancel(notificationId)
            ReminderScheduler.setEnabled(context, enabled = false)
        }
    }
}
