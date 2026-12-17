package com.tulibun.app.domain

import java.math.BigInteger

enum class BudgetStatus {
    OK,
    ATTENTION,
    NEAR_LIMIT,
    EXCEEDED,
}

fun budgetStatus(spentAmount: Long, limitAmount: Long?): BudgetStatus? {
    if (limitAmount == null) return null
    require(spentAmount >= 0) { "Tổng chi không thể âm" }
    require(limitAmount > 0) { "Ngân sách phải lớn hơn 0" }

    // Compare integer cross-products so thresholds stay exact even for very large amounts.
    val spentTimes100 = BigInteger.valueOf(spentAmount).multiply(BigInteger.valueOf(100))
    val limit = BigInteger.valueOf(limitAmount)
    return when {
        spentTimes100 < limit.multiply(BigInteger.valueOf(70)) -> BudgetStatus.OK
        spentTimes100 < limit.multiply(BigInteger.valueOf(90)) -> BudgetStatus.ATTENTION
        spentTimes100 <= limit.multiply(BigInteger.valueOf(100)) -> BudgetStatus.NEAR_LIMIT
        else -> BudgetStatus.EXCEEDED
    }
}

fun budgetRemaining(limitAmount: Long, spentAmount: Long): Long {
    require(limitAmount > 0) { "Ngân sách phải lớn hơn 0" }
    require(spentAmount >= 0) { "Tổng chi không thể âm" }
    return Math.subtractExact(limitAmount, spentAmount)
}
