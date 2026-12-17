package com.tulibun.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val vietnameseLocale = Locale("vi", "VN")
private val dayFormatter = DateTimeFormatter.ofPattern("dd/MM", vietnameseLocale)

fun formatDayMonth(date: LocalDate): String = date.format(dayFormatter)
