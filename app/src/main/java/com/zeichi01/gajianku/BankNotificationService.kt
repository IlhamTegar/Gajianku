package com.zeichi01.gajianku

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import com.zeichi01.gajianku.domain.BankNotificationParser
import com.zeichi01.gajianku.domain.SupportedBanks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.security.MessageDigest

class BankNotificationService : NotificationListenerService() {

    private val db by lazy { AppDatabase.getInstance(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        val senderBank = SupportedBanks.displayNameForPackage(packageName) ?: return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val notificationText = "$title $text".trim()

        if (BankNotificationParser.isOutgoingTransaction(notificationText)) return
        if (!BankNotificationParser.isIncomingTransaction(notificationText)) return

        val parseError = BankNotificationParser.incomingParseFailureReason(notificationText)
        val amount = BankNotificationParser.parseAmount(notificationText)
            ?.takeIf { it > 0 }
        val dedupeKey = dedupeKey(packageName, sbn.key, sbn.postTime, notificationText)

        scope.launch {
            val user = db.userDao().getUserOnce() ?: return@launch
            if (user.bankName != senderBank) return@launch

            val candidate = if (amount == null) {
                IncomingNotification(
                    rawText = "Pemasukan terdeteksi dari $senderBank",
                    sourcePackage = packageName,
                    status = "PARSE_FAILED",
                    createdAt = sbn.postTime,
                    dedupeKey = dedupeKey,
                    parseError = parseError?.let { "$it Isi nominal secara manual untuk meninjau pemasukan ini." }
                )
            } else {
                IncomingNotification(
                    rawText = "Pemasukan dari $senderBank sebesar Rp $amount",
                    sourcePackage = packageName,
                    parsedAmount = amount,
                    createdAt = sbn.postTime,
                    dedupeKey = dedupeKey
                )
            }
            val savedId = db.notificationDao().insertIncoming(candidate)
            if (savedId == -1L) {
                Log.d(TAG, "Notifikasi pemasukan duplikat diabaikan")
            } else if (amount == null) {
                Log.w(TAG, "Nominal pemasukan dari $senderBank tidak terbaca")
            } else {
                Log.d(TAG, "Pemasukan baru masuk ke inbox: $senderBank")
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }


    private fun dedupeKey(
        packageName: String,
        notificationKey: String,
        postedAt: Long,
        text: String
    ): String {
        val bytes = "$packageName|$notificationKey|$postedAt|$text".toByteArray()
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    private companion object {
        const val TAG = "BankNotificationService"
    }
}
