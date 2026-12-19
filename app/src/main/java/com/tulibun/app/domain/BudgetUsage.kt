package com.tulibun.app.domain

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

data class BudgetUsage(
    val spent: Long,
    val limit: Long,
) {
    init {
        require(spent >= 0)
        require(limit > 0)
    }

    val remaining: Long = budgetRemaining(limit, spent)
    val status: BudgetStatus = requireNotNull(budgetStatus(spent, limit))
    val percent: BigInteger = BigDecimal.valueOf(spent)
        .multiply(BigDecimal.valueOf(100))
        .divide(BigDecimal.valueOf(limit), 0, RoundingMode.HALF_UP)
        .toBigIntegerExact()
}

fun roundedThousands(amount: Long): Long {
    require(amount >= 0)
    return amount / 1000 + if (amount % 1000 >= 500) 1 else 0
}
