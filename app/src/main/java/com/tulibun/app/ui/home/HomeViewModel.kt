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
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class HomeUiState(
    val month: YearMonth = YearMonth.now(),
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val stats: MonthStats? = null,
    val totalBudget: Budget? = null,
    val loading: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val budgets: BudgetRepository,
) : ViewModel() {
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val zone = ZoneId.systemDefault()
    private val monthTransactions = selectedMonth.flatMapLatest { transactions.observeMonth(it, zone) }
    private val monthBudgets = selectedMonth.flatMapLatest { budgets.observeForMonth(it) }

    val uiState = combine(selectedMonth, monthTransactions, monthBudgets, categories.observeCategories(includeArchived = true)) { month, items, budgetItems, categoryItems ->
        HomeUiState(
            month = month,
            transactions = items,
            categories = categoryItems,
            stats = calculateMonthStats(items, month, zone, 0),
            totalBudget = budgetItems.firstOrNull { it.categoryId == null },
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun previousMonth() { selectedMonth.value = selectedMonth.value.minusMonths(1) }
    fun nextMonth() { selectedMonth.value = selectedMonth.value.plusMonths(1) }
}

class HomeViewModelFactory(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val budgets: BudgetRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HomeViewModel(transactions, categories, budgets) as T
}
