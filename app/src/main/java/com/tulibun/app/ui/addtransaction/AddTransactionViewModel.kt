package com.tulibun.app.ui.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.data.repository.TransactionRepository
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class AddTransactionUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amountDigits: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val editing: Transaction? = null,
    val loading: Boolean = true,
    val loadError: Boolean = false,
)

sealed interface SaveTransactionResult {
    data class Saved(val current: Transaction, val previous: Transaction?) : SaveTransactionResult
    data object MissingCategory : SaveTransactionResult
    data object Failed : SaveTransactionResult
}

class AddTransactionViewModel(
    private val repository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionId: Long?,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = AddTransactionUiState()
        viewModelScope.launch {
          try {
            val allCategories = categoryRepository.observeCategories(includeArchived = transactionId != null).first()
            val existing = transactionId?.let { repository.findById(it) }
            check(transactionId == null || existing != null)
            _uiState.value = if (existing == null) {
                val first = allCategories.firstOrNull { it.type == TransactionType.EXPENSE }
                AddTransactionUiState(categories = allCategories, selectedCategoryId = first?.id, loading = false)
            } else {
                val localDate = Instant.ofEpochMilli(existing.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate()
                AddTransactionUiState(
                    type = existing.type,
                    amountDigits = existing.amount.toString(),
                    categories = allCategories.filter { !it.isArchived || it.id == existing.categoryId },
                    selectedCategoryId = existing.categoryId,
                    note = existing.note.orEmpty(),
                    date = localDate,
                    editing = existing,
                    loading = false,
                )
            }
          } catch (cancelled: CancellationException) {
            throw cancelled
          } catch (_: Exception) {
            _uiState.value = AddTransactionUiState(loading = false, loadError = true)
          }
        }
    }

    fun setType(type: TransactionType) {
        val current = _uiState.value
        val category = current.categories.firstOrNull { it.type == type && !it.isArchived }
        _uiState.value = current.copy(type = type, selectedCategoryId = category?.id)
    }

    fun selectCategory(id: Long) { _uiState.value = _uiState.value.copy(selectedCategoryId = id) }
    fun setNote(note: String) { _uiState.value = _uiState.value.copy(note = note) }
    fun setDate(date: LocalDate) { _uiState.value = _uiState.value.copy(date = date) }

    fun enterDigits(value: String) {
        val state = _uiState.value
        if (state.amountDigits.length + value.length > 12) return
        val digits = (state.amountDigits + value).trimStart('0')
        _uiState.value = state.copy(amountDigits = digits)
    }

    fun deleteDigit() {
        val state = _uiState.value
        _uiState.value = state.copy(amountDigits = state.amountDigits.dropLast(1))
    }

    fun clearAmount() { _uiState.value = _uiState.value.copy(amountDigits = "") }

    suspend fun save(): SaveTransactionResult {
        val state = _uiState.value
        val categoryId = state.selectedCategoryId ?: return SaveTransactionResult.MissingCategory
        val amount = state.amountDigits.toLongOrNull() ?: 0L
        if (amount <= 0L) return SaveTransactionResult.Failed
        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val occurredAt = if (state.date == LocalDate.now(zone)) now else state.date.atTime(LocalTime.NOON).atZone(zone).toInstant().toEpochMilli()
        val previous = state.editing
        val transaction = Transaction(
            id = previous?.id ?: 0L,
            type = state.type,
            amount = amount,
            categoryId = categoryId,
            note = state.note.trim().takeIf(String::isNotEmpty),
            occurredAt = occurredAt,
            createdAt = previous?.createdAt ?: now,
            updatedAt = now,
        )
        return try {
            if (previous == null) {
                val id = repository.add(transaction)
                SaveTransactionResult.Saved(transaction.copy(id = id), null)
            } else {
                repository.update(transaction)
                SaveTransactionResult.Saved(transaction, previous)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            SaveTransactionResult.Failed
        }
    }

    suspend fun deleteEditing(): Transaction? {
        val transaction = _uiState.value.editing ?: return null
        return if (repository.delete(transaction.id)) transaction else null
    }
}

class AddTransactionViewModelFactory(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
    private val transactionId: Long?,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AddTransactionViewModel(transactions, categories, transactionId) as T
}
