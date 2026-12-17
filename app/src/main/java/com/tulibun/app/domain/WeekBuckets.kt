package com.tulibun.app.domain

data class WeekBucket(val weekNumber: Int, val startDay: Int, val endDay: Int)

fun weekBuckets(daysInMonth: Int): List<WeekBucket> {
    require(daysInMonth in 28..31) { "Tháng phải có từ 28 đến 31 ngày" }
    return listOf(
        WeekBucket(1, 1, 7),
        WeekBucket(2, 8, 14),
        WeekBucket(3, 15, 21),
        WeekBucket(4, 22, daysInMonth),
    )
}

fun weekNumberForDay(dayOfMonth: Int, daysInMonth: Int): Int {
    require(daysInMonth in 28..31) { "Tháng phải có từ 28 đến 31 ngày" }
    require(dayOfMonth in 1..daysInMonth) { "Ngày không thuộc tháng" }
    return minOf(4, (dayOfMonth - 1) / 7 + 1)
}
