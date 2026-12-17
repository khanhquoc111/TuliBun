package com.tulibun.app.domain

import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

data class WeeklyExpense(val bucket: WeekBucket, val amount: Long)

data class CategoryExpense(
    val categoryId: Long,
    val amount: Long,
    val percentOfTotal: Int,
)

data class MonthStats(
    val totalExpense: Long,
    val totalIncome: Long,
    val balance: Long,
    val spendingChangePercent: BigDecimal?,
    val savingsComparedToPrevious: Long?,
    val weeklyExpenses: List<WeeklyExpense>,
    val topExpenseCategories: List<CategoryExpense>,
)

fun calculateMonthStats(
    transactions: Iterable<Transaction>,
    month: YearMonth,
    zoneId: ZoneId,
    previousMonthExpense: Long,
): MonthStats {
    require(previousMonthExpense >= 0) { "Tổng chi tháng trước không thể âm" }

    val inMonth = transactions.filter { transaction ->
        Instant.ofEpochMilli(transaction.occurredAt).atZone(zoneId).let {
            it.year == month.year && it.monthValue == month.monthValue
        }
    }
    val expenses = inMonth.filter { it.type == TransactionType.EXPENSE }
    val incomes = inMonth.filter { it.type == TransactionType.INCOME }
    val totalExpense = sumAmounts(expenses)
    val totalIncome = sumAmounts(incomes)
    val daysInMonth = month.lengthOfMonth()
    val buckets = weekBuckets(daysInMonth)
    val weeklyTotals = LongArray(buckets.size)

    expenses.forEach { transaction ->
        val day = Instant.ofEpochMilli(transaction.occurredAt).atZone(zoneId).dayOfMonth
        val weekIndex = weekNumberForDay(day, daysInMonth) - 1
        weeklyTotals[weekIndex] = Math.addExact(weeklyTotals[weekIndex], transaction.amount)
    }

    val categoryAmounts = expenses.groupBy(Transaction::categoryId).mapValues { (_, items) -> sumAmounts(items) }
    val topCategories = if (totalExpense == 0L) {
        emptyList()
    } else {
        categoryAmounts.entries
            .sortedWith(compareByDescending<Map.Entry<Long, Long>> { it.value }.thenBy { it.key })
            .take(5)
            .map { (categoryId, amount) ->
                val percent = BigDecimal.valueOf(amount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalExpense), 0, RoundingMode.HALF_UP)
                    .intValueExact()
                CategoryExpense(categoryId, amount, percent)
            }
    }

    val spendingChange = if (previousMonthExpense == 0L) {
        null
    } else {
        BigDecimal.valueOf(totalExpense)
            .subtract(BigDecimal.valueOf(previousMonthExpense))
            .multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(previousMonthExpense), 1, RoundingMode.HALF_UP)
    }

    return MonthStats(
        totalExpense = totalExpense,
        totalIncome = totalIncome,
        balance = Math.subtractExact(totalIncome, totalExpense),
        spendingChangePercent = spendingChange,
        savingsComparedToPrevious = if (previousMonthExpense > totalExpense) previousMonthExpense - totalExpense else null,
        weeklyExpenses = buckets.mapIndexed { index, bucket -> WeeklyExpense(bucket, weeklyTotals[index]) },
        topExpenseCategories = topCategories,
    )
}

private fun sumAmounts(transactions: Iterable<Transaction>): Long =
    transactions.fold(0L) { total, transaction -> Math.addExact(total, transaction.amount) }
