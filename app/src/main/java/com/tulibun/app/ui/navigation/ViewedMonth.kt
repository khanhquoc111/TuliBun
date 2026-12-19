package com.tulibun.app.ui.navigation

import androidx.lifecycle.ViewModel
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ViewedMonth : ViewModel() {
    private val selected = MutableStateFlow(YearMonth.now())
    val month = selected.asStateFlow()

    fun select(month: YearMonth) {
        selected.value = month
    }
}
