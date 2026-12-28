package com.siyammoshari.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BengaliFormatterTest {

    @Test
    fun convertsAsciiDigitsToBengaliDigits() {
        assertEquals("০১২৩৪৫৬৭৮৯", BengaliFormatter.toBengaliDigits("0123456789"))
    }

    @Test
    fun formatsTakaWithSouthAsianCommaGrouping() {
        assertEquals("৳৫৫০", BengaliFormatter.formatTaka(550.0))
        assertEquals("৳১২,৫০০", BengaliFormatter.formatTaka(12500.0))
        assertEquals("৳১,২৫,০০০", BengaliFormatter.formatTaka(125000.0))
        assertEquals("৳৪৭০.৫০", BengaliFormatter.formatTaka(470.5))
    }
}
