package com.tulibun.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tulibun.app.data.repository.BudgetRepository
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.data.repository.TransactionRepository
import com.tulibun.app.domain.MonthStats
import com.tulibun.app.domain.calculateMonthStats
import com.tulibun.app.domain.model.Budget
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.ui.navigation.ViewedMonth
import com.tulibun.app.ui.LoadController
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class HomeUiState(
    val month: YearMonth = YearMonth.now(),
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val stats: MonthStats? = null,
    val totalBudget: Budget? = null,
    val loading: Boolean = true,
    val loadError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val budgets: BudgetRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModel() {
    private val zone = ZoneId.systemDefault()
    private val loader = LoadController()
    fun retryLoad() = loader.retry()
    val uiState = loader.observe({ HomeUiState(loading = false, loadError = true) }) {
      viewedMonth.month.flatMapLatest { month ->
      combine(transactions.observeMonth(month, zone), budgets.observeForMonth(month), categories.observeCategories(includeArchived = true)) { items, budgetItems, categoryItems ->
        HomeUiState(
            month = month,
            transactions = items,
            categories = categoryItems,
            stats = calculateMonthStats(items, month, zone, 0),
            totalBudget = budgetItems.firstOrNull { it.categoryId == null },
            loading = false,
        )
      }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun setMonth(month: YearMonth) = viewedMonth.select(month)
}

class HomeViewModelFactory(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val budgets: BudgetRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HomeViewModel(transactions, categories, budgets, viewedMonth) as T
}
