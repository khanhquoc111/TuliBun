package com.tulibun.app.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tulibun.app.R
import com.tulibun.app.data.repository.BudgetRepository
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.data.repository.TransactionRepository
import com.tulibun.app.domain.BudgetStatus
import com.tulibun.app.domain.BudgetUsage
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.TransactionType
import com.tulibun.app.ui.navigation.ViewedMonth
import com.tulibun.app.ui.LoadController
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryBudgetUi(val category: Category, val usage: BudgetUsage)

data class BudgetUiState(
    val month: YearMonth = YearMonth.now(),
    val spent: Long = 0,
    val totalLimit: Long? = null,
    val categoryBudgets: List<CategoryBudgetUi> = emptyList(),
    val availableCategories: List<Category> = emptyList(),
    val loading: Boolean = true,
    val loadError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(
    private val budgets: BudgetRepository,
    transactions: TransactionRepository,
    categories: CategoryRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModel() {
    private val zone = ZoneId.systemDefault()
    private val openedMonth = MutableStateFlow<YearMonth?>(null)
    val month = viewedMonth.month
    private val _error = MutableStateFlow<Int?>(null)
    val error = _error.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val loader = LoadController()
    fun retryLoad() = loader.retry()

    val uiState = loader.observe({ BudgetUiState(loading = false, loadError = true) }) {
      viewedMonth.month.flatMapLatest { month ->
        combine(
            transactions.observeMonth(month, zone),
            budgets.observeForMonth(month),
            categories.observeCategories(includeArchived = true),
            openedMonth,
        ) { items, limits, categoryItems, opened ->
            val expenses = items.filter { it.type == TransactionType.EXPENSE }
            val spentByCategory = expenses.groupBy { it.categoryId }.mapValues { (_, values) ->
                values.fold(0L) { total, item -> Math.addExact(total, item.amount) }
            }
            val byId = categoryItems.associateBy { it.id }
            val categoryLimits = limits.filter { it.categoryId != null }
            BudgetUiState(
                month = month,
                spent = spentByCategory.values.fold(0L, Math::addExact),
                totalLimit = limits.firstOrNull { it.categoryId == null }?.limitAmount,
                categoryBudgets = categoryLimits.mapNotNull { limit ->
                    val category = byId[limit.categoryId] ?: return@mapNotNull null
                    CategoryBudgetUi(category, BudgetUsage(spentByCategory[category.id] ?: 0, limit.limitAmount))
                }.sortedWith(compareByDescending<CategoryBudgetUi> {
                    it.usage.status == BudgetStatus.EXCEEDED
                }.thenByDescending {
                    it.usage.status == BudgetStatus.NEAR_LIMIT
                }.thenBy { it.category.sortOrder }),
                availableCategories = categoryItems.filter {
                    it.type == TransactionType.EXPENSE && !it.isArchived && categoryLimits.none { limit -> limit.categoryId == it.id }
                },
                loading = opened != month,
            )
        }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState())

    fun openMonth(month: YearMonth) {
        viewModelScope.launch {
            try {
                budgets.openMonth(month)
                if (viewedMonth.month.value == month) openedMonth.value = month
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _error.value = R.string.budget_error_open
                if (viewedMonth.month.value == month) openedMonth.value = month
            }
        }
    }

    fun selectMonth(month: YearMonth) = viewedMonth.select(month)

    fun save(month: YearMonth, categoryId: Long?, amount: Long, onSuccess: () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        viewModelScope.launch {
            try {
                budgets.save(month, categoryId, amount)
                _error.value = null
                onSuccess()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _error.value = R.string.budget_error_save
            } finally {
                _busy.value = false
            }
        }
    }

    fun delete(month: YearMonth, categoryId: Long, onSuccess: () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        viewModelScope.launch {
            try {
                budgets.deleteCategory(month, categoryId)
                _error.value = null
                onSuccess()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _error.value = R.string.budget_error_delete
            } finally {
                _busy.value = false
            }
        }
    }

    fun clearError() { _error.value = null }
}

class BudgetViewModelFactory(
    private val budgets: BudgetRepository,
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        BudgetViewModel(budgets, transactions, categories, viewedMonth) as T
}
