package com.tulibun.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.data.repository.TransactionRepository
import com.tulibun.app.domain.MonthStats
import com.tulibun.app.domain.calculateMonthStats
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.TransactionType
import com.tulibun.app.ui.navigation.ViewedMonth
import com.tulibun.app.ui.LoadController
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val month: YearMonth = YearMonth.now(),
    val stats: MonthStats? = null,
    val previousExpense: Long = 0,
    val categories: List<Category> = emptyList(),
    val expenseCategoryCount: Int = 0,
    val loadError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    transactions: TransactionRepository,
    categories: CategoryRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModel() {
    private val zone = ZoneId.systemDefault()
    private val loader = LoadController()
    fun retryLoad() = loader.retry()
    val uiState = loader.observe({ StatsUiState(loadError = true) }) {
      viewedMonth.month.flatMapLatest { month ->
        combine(
            transactions.observeMonth(month, zone),
            transactions.observeMonth(month.minusMonths(1), zone),
            categories.observeCategories(includeArchived = true),
        ) { current, previous, categoryItems ->
            val previousExpense = previous.filter { it.type == TransactionType.EXPENSE }
                .fold(0L) { total, item -> Math.addExact(total, item.amount) }
            StatsUiState(
                month = month,
                stats = calculateMonthStats(current, month, zone, previousExpense),
                previousExpense = previousExpense,
                categories = categoryItems,
                expenseCategoryCount = current.filter { it.type == TransactionType.EXPENSE }.map { it.categoryId }.distinct().size,
            )
        }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun selectMonth(month: YearMonth) = viewedMonth.select(month)
}

class StatsViewModelFactory(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        StatsViewModel(transactions, categories, viewedMonth) as T
}
