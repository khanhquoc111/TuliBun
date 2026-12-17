package com.tulibun.app.domain

import java.math.BigInteger

enum class TulipStage {
    OPEN,
    HALF,
    BUD,
    WILTED,
    NO_BUDGET,
}

fun tulipStage(spentAmount: Long, limitAmount: Long?): TulipStage {
    if (limitAmount == null) return TulipStage.NO_BUDGET
    require(spentAmount >= 0) { "Tổng chi không thể âm" }
    require(limitAmount > 0) { "Ngân sách phải lớn hơn 0" }

    val remaining = BigInteger.valueOf(limitAmount).subtract(BigInteger.valueOf(spentAmount))
    if (remaining.signum() < 0) return TulipStage.WILTED

    val remainingTimes100 = remaining.multiply(BigInteger.valueOf(100))
    val limit = BigInteger.valueOf(limitAmount)
    return when {
        remainingTimes100 >= limit.multiply(BigInteger.valueOf(50)) -> TulipStage.OPEN
        remainingTimes100 >= limit.multiply(BigInteger.valueOf(20)) -> TulipStage.HALF
        else -> TulipStage.BUD
    }
}
