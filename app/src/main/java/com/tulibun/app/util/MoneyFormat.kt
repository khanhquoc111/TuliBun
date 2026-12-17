package com.tulibun.app.util

fun formatMoney(amount: Long): String {
    val digits = amount.toString()
    val isNegative = digits.startsWith('-')
    val unsignedDigits = if (isNegative) digits.drop(1) else digits
    val grouped = buildString(unsignedDigits.length + unsignedDigits.length / 3) {
        unsignedDigits.forEachIndexed { index, digit ->
            if (index > 0 && (unsignedDigits.length - index) % 3 == 0) append('.')
            append(digit)
        }
    }
    return (if (isNegative) "-" else "") + grouped + " ₫"
}
