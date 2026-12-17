package com.tulibun.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatTest {
    @Test fun `formats grouped dong values without locale dependency`() {
        assertEquals("1.250.000 ₫", formatMoney(1_250_000))
        assertEquals("0 ₫", formatMoney(0))
        assertEquals("-45.000 ₫", formatMoney(-45_000))
        assertEquals("-9.223.372.036.854.775.808 ₫", formatMoney(Long.MIN_VALUE))
    }
}
