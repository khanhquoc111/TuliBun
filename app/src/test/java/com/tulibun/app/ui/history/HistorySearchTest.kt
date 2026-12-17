package com.tulibun.app.ui.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HistorySearchTest {
    @Test fun `search normalization ignores case and Vietnamese tone marks`() {
        assertEquals("ca phe da", normalizeHistoryQuery("Cà Phê Đá"))
        assertTrue(normalizeHistoryQuery("Cà phê sữa đá").contains(normalizeHistoryQuery("CA PHE")))
    }
}
