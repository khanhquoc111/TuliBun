package com.tulibun.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetStatusTest {
    @Test fun `status thresholds are inclusive at documented boundaries`() {
        assertEquals(BudgetStatus.OK, budgetStatus(69, 100))
        assertEquals(BudgetStatus.ATTENTION, budgetStatus(70, 100))
        assertEquals(BudgetStatus.ATTENTION, budgetStatus(89, 100))
        assertEquals(BudgetStatus.NEAR_LIMIT, budgetStatus(90, 100))
        assertEquals(BudgetStatus.NEAR_LIMIT, budgetStatus(100, 100))
        assertEquals(BudgetStatus.EXCEEDED, budgetStatus(101, 100))
    }

    @Test fun `status handles absent budget and values near Long maximum`() {
        assertNull(budgetStatus(50, null))
        assertEquals(BudgetStatus.OK, budgetStatus(Long.MAX_VALUE / 2, Long.MAX_VALUE))
    }

    @Test fun `remaining may be negative after exceeding budget`() {
        assertEquals(-10L, budgetRemaining(100, 110))
    }
}
