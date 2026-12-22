package com.tulibun.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.data.repository.TransactionRepository
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.ui.navigation.ViewedMonth
import com.tulibun.app.ui.LoadController
import java.text.Normalizer
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi

data class HistoryUiState(
    val month: YearMonth = YearMonth.now(),
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val query: String = "",
    val selectedCategoryId: Long? = null,
    val loading: Boolean = true,
    val loadError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val repository: TransactionRepository,
    categoryRepository: CategoryRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val categoryId = MutableStateFlow<Long?>(null)
    private val loader = LoadController()
    fun retryLoad() = loader.retry()
    val uiState = loader.observe({ HistoryUiState(loading = false, loadError = true) }) {
      viewedMonth.month.flatMapLatest { selectedMonth ->
      combine(repository.observeMonth(selectedMonth, ZoneId.systemDefault()), categoryRepository.observeCategories(includeArchived = true), query, categoryId) { items, categories, text, selectedId ->
        val normalizedQuery = normalizeHistoryQuery(text)
        val categoryNames = categories.associate { it.id to it.name }
        val filtered = items.filter { item ->
            (selectedId == null || item.categoryId == selectedId) &&
                (normalizedQuery.isBlank() || normalizeHistoryQuery(item.note.orEmpty()).contains(normalizedQuery) ||
                    normalizeHistoryQuery(categoryNames[item.categoryId].orEmpty()).contains(normalizedQuery))
        }
        HistoryUiState(selectedMonth, filtered, categories, text, selectedId, loading = false)
      }
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setQuery(value: String) { query.value = value }
    fun selectCategory(id: Long?) { categoryId.value = id }
    fun setMonth(value: YearMonth) = viewedMonth.select(value)
}

class HistoryViewModelFactory(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val viewedMonth: ViewedMonth,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = HistoryViewModel(transactions, categories, viewedMonth) as T
}

internal fun normalizeHistoryQuery(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
    .replace(Regex("\\p{Mn}+"), "")
    .replace('đ', 'd')
    .replace('Đ', 'D')
    .lowercase()
