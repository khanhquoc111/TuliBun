package com.tulibun.app.domain

import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import java.math.BigDecimal
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthStatsTest {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    private val month = YearMonth.of(2025, 1)

    @Test fun `calculates totals balance month change and weekly expense`() {
        val result = calculateMonthStats(
            listOf(
                transaction(TransactionType.EXPENSE, 25_000, 2, "2025-01-07T16:59:59Z"),
                transaction(TransactionType.EXPENSE, 50_000, 2, "2025-01-07T17:00:00Z"),
                transaction(TransactionType.INCOME, 200_000, 1, "2025-01-15T00:00:00Z"),
                transaction(TransactionType.EXPENSE, 10_000, 3, "2025-02-01T00:00:00Z"),
            ), month, zone, 100_000,
        )
        assertEquals(75_000L, result.totalExpense)
        assertEquals(200_000L, result.totalIncome)
        assertEquals(125_000L, result.balance)
        assertEquals(BigDecimal("-25.0"), result.spendingChangePercent)
        assertEquals(25_000L, result.savingsComparedToPrevious)
        assertEquals(25_000L, result.weeklyExpenses.first().amount)
        assertEquals(50_000L, result.weeklyExpenses[1].amount)
        assertEquals(0L, result.weeklyExpenses.last().amount)
    }

    @Test fun `zero previous spending has no percentage and increased spending has no savings`() {
        val zeroPrevious = calculateMonthStats(listOf(transaction(TransactionType.EXPENSE, 100, 1, "2025-01-01T00:00:00Z")), month, zone, 0)
        val increased = calculateMonthStats(listOf(transaction(TransactionType.EXPENSE, 101, 1, "2025-01-01T00:00:00Z")), month, zone, 100)
        assertNull(zeroPrevious.spendingChangePercent)
        assertNull(increased.savingsComparedToPrevious)
    }

    @Test fun `top categories are sorted limited to five with correct percentages`() {
        val transactions = (1L..6L).map { category ->
            transaction(TransactionType.EXPENSE, category * 100, category, "2025-01-10T00:00:00Z")
        }
        val result = calculateMonthStats(transactions, month, zone, 0)
        assertEquals(listOf(6L, 5L, 4L, 3L, 2L), result.topExpenseCategories.map { it.categoryId })
        assertEquals(200L, result.topExpenseCategories.last().amount)
        assertEquals(29, result.topExpenseCategories.first().percentOfTotal)
        assertEquals(10, result.topExpenseCategories.last().percentOfTotal)
    }

    private fun transaction(type: TransactionType, amount: Long, categoryId: Long, instant: String) = Transaction(
        type = type,
        amount = amount,
        categoryId = categoryId,
        occurredAt = java.time.Instant.parse(instant).toEpochMilli(),
        createdAt = 0,
        updatedAt = 0,
    )
}
