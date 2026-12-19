package com.zeichi01.gajianku.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SupportedBanksTest {

    @Test
    fun recognizesSupportedBankPackages() {
        assertEquals("BCA", SupportedBanks.displayNameForPackage("com.bca"))
        assertEquals("GoPay", SupportedBanks.displayNameForPackage("com.gojek.gopay"))
        assertEquals("BCA", SupportedBanks.displayNameForPackage("com.android.shell"))
    }

    @Test
    fun rejectsUnrecognizedPackages() {
        assertNull(SupportedBanks.displayNameForPackage("com.example.social"))
        assertNull(SupportedBanks.displayNameForPackage("id.bni.mobile"))
    }
}
