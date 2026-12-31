package com.zeichi01.gajianku.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BankNotificationParserTest {

    @Test
    fun parsesIndonesianRupiahAmount() {
        assertEquals(1_250_000L, BankNotificationParser.parseAmount("Kredit masuk Rp 1.250.000"))
    }

    @Test
    fun acceptsIncomingTransactionWithPositiveAmount() {
        assertTrue(BankNotificationParser.isValidIncomingTransaction("Dana masuk Rp 250.000"))
    }

    @Test
    fun reportsOnlyIncomingNotificationsThatNeedAmountCorrection() {
        assertEquals(
            "Nominal tidak terbaca.",
            BankNotificationParser.incomingParseFailureReason("Kredit masuk")
        )
        assertEquals(
            "Nominal tidak terbaca.",
            BankNotificationParser.incomingParseFailureReason("Dana diterima Rp 0")
        )
        assertEquals(
            null,
            BankNotificationParser.incomingParseFailureReason("Kredit masuk Rp 100.000")
        )
        assertEquals(
            null,
            BankNotificationParser.incomingParseFailureReason("Transfer keluar Rp 100.000")
        )
        assertEquals(
            null,
            BankNotificationParser.incomingParseFailureReason("Promo belanja")
        )
    }

    @Test
    fun recognizesSupportedBankIncomingWording() {
        val incomingExamples = listOf(
            "BCA: Transferan masuk sebesar Rp1.000.000",
            "BRI: Uang masuk Rp 250.000",
            "Mandiri: Kredit masuk Rp 1.250.000",
            "DANA: Top up berhasil Rp 100.000",
            "DANA: Berhasil topup saldo Rp 200.000 dari [bank/e-wallet]. Lihat detailnya di sini!",
            "GoPay: Anda menerima Rp 75.000"
        )

        incomingExamples.forEach { notification ->
            assertTrue(notification, BankNotificationParser.isValidIncomingTransaction(notification))
        }
    }

    @Test
    fun rejectsSupportedBankOutgoingWording() {
        val outgoingExamples = listOf(
            "BCA: Debit Rp 75.000",
            "BRI: Transfer keluar Rp 100.000",
            "Mandiri: Pembayaran berhasil Rp 125.000",
            "DANA: Pembelian berhasil Rp 50.000",
            "GoPay: Uang keluar Rp 25.000"
        )

        outgoingExamples.forEach { notification ->
            assertFalse(notification, BankNotificationParser.isValidIncomingTransaction(notification))
        }
    }

    @Test
    fun parsesBankSpecificNotificationFormatsForEverySupportedPackage() {
        val examples = listOf(
            Triple("com.bca", "BCA: Transferan masuk sebesar Rp1.000.000", 1_000_000L),
            Triple("com.bankmandiri.mandiri", "Mandiri: Kredit masuk IDR 1.250.000,00", 1_250_000L),
            Triple("id.co.bri.brimo", "BRI: Kredit masuk Rp. 850.000", 850_000L),
            Triple("com.gojek.gopay", "GoPay: Anda menerima Rp 75.000", 75_000L),
            Triple("id.dana", "DANA: Top up berhasil Rp 40.000", 40_000L)
        )

        examples.forEach { (packageName, notification, expectedAmount) ->
            assertTrue(packageName, SupportedBanks.displayNameForPackage(packageName) != null)
            assertTrue(notification, BankNotificationParser.isValidIncomingTransaction(notification))
            assertEquals(notification, expectedAmount, BankNotificationParser.parseAmount(notification))
        }
    }

    @Test
    fun rejectsOutgoingAndUnrelatedNotifications() {
        assertFalse(BankNotificationParser.isValidIncomingTransaction("Transfer keluar Rp 75.000"))
        assertFalse(BankNotificationParser.isValidIncomingTransaction("Promo belanja Rp 75.000"))
        assertFalse(BankNotificationParser.isValidIncomingTransaction("Kredit masuk"))
    }
}
