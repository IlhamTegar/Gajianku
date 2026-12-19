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
    fun rejectsOutgoingAndUnrelatedNotifications() {
        assertFalse(BankNotificationParser.isValidIncomingTransaction("Transfer keluar Rp 75.000"))
        assertFalse(BankNotificationParser.isValidIncomingTransaction("Promo belanja Rp 75.000"))
        assertFalse(BankNotificationParser.isValidIncomingTransaction("Kredit masuk"))
    }
}
