package com.zeichi01.gajianku

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.IncomingNotification
import com.zeichi01.gajianku.domain.BankNotificationParser
import com.zeichi01.gajianku.domain.SupportedBanks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.security.MessageDigest

class BankNotificationService : NotificationListenerService() {

    private val db by lazy { AppDatabase.getInstance(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.i(TAG, "Notification listener connected")
    }

    override fun onListenerDisconnected() {
        Log.w(TAG, "Notification listener disconnected")
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        val senderBank = SupportedBanks.displayNameForPackage(packageName) ?: return
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val notificationText = "$title $text".trim()

        if (BankNotificationParser.isOutgoingTransaction(notificationText)) {
            Log.d(TAG, "Notification ignored: outgoing transaction source=$senderBank")
            return
        }
        if (!BankNotificationParser.isIncomingTransaction(notificationText)) {
            Log.d(TAG, "Notification ignored: not classified as income source=$senderBank")
            return
        }

        val parseError = BankNotificationParser.incomingParseFailureReason(notificationText)
        val amount = BankNotificationParser.parseAmount(notificationText)
            ?.takeIf { it > 0 }
        val dedupeKey = dedupeKey(packageName, sbn.key, sbn.postTime, notificationText)

        scope.launch {
            try {
                val user = db.userDao().getUserOnce()
                if (user == null) {
                    Log.w(TAG, "Incoming notification ignored: no user profile source=$senderBank")
                    return@launch
                }
                if (user.bankName != senderBank) {
                    Log.d(
                        TAG,
                        "Incoming notification ignored: selected bank mismatch source=$senderBank selected=${user.bankName}",
                    )
                    return@launch
                }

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
                    Log.d(TAG, "Incoming notification ignored: duplicate source=$senderBank")
                } else if (amount == null) {
                    Log.w(TAG, "Incoming candidate saved with parse failure source=$senderBank")
                } else {
                    Log.i(TAG, "Incoming candidate saved to inbox source=$senderBank")
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Log.e(
                    TAG,
                    "Failed to process supported notification source=$senderBank error=${error.javaClass.simpleName}"
                )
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
