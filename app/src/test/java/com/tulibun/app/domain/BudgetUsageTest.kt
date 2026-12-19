package com.tulibun.app.domain

import java.math.BigInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BudgetUsageTest {
    @Test fun `usage keeps actual percentage beyond the limit`() {
        val usage = BudgetUsage(112, 100)
        assertEquals(BigInteger.valueOf(112), usage.percent)
        assertEquals(-12L, usage.remaining)
        assertEquals(BudgetStatus.EXCEEDED, usage.status)
    }

    @Test fun `percentage rounds halves up without overflowing`() {
        assertEquals(BigInteger.valueOf(57), BudgetUsage(565, 1000).percent)
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(100)), BudgetUsage(Long.MAX_VALUE, 1).percent)
        assertThrows(IllegalArgumentException::class.java) { BudgetUsage(1, 0) }
    }

    @Test fun `weekly labels round to nearest thousand`() {
        assertEquals(0L, roundedThousands(499))
        assertEquals(1L, roundedThousands(500))
        assertEquals(680L, roundedThousands(680_000))
        assertEquals(Long.MAX_VALUE / 1000 + 1, roundedThousands(Long.MAX_VALUE))
    }
}
