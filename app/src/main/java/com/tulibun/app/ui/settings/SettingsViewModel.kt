package com.tulibun.app.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tulibun.app.R
import com.tulibun.app.data.csv.CsvReadResult
import com.tulibun.app.data.prefs.AppSettings
import com.tulibun.app.data.prefs.SettingsStore
import com.tulibun.app.data.repository.BackupRepository
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.domain.CategoryColorAlreadyInUse
import com.tulibun.app.domain.NoAvailableCategoryColor
import com.tulibun.app.domain.model.Category
import com.tulibun.app.reminder.ReminderScheduler
import com.tulibun.app.ui.LoadController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsNotice(val id: Long, val text: Int, val args: List<Any> = emptyList(), val openSettings: Boolean = false)
data class SettingsActions(val busy: Boolean = false, val pending: CsvReadResult? = null, val notice: SettingsNotice? = null)
data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val categories: List<Category> = emptyList(),
    val actions: SettingsActions = SettingsActions(),
    val loadError: Boolean = false,
)

class SettingsViewModel(
    settings: SettingsStore,
    private val categories: CategoryRepository,
    private val backup: BackupRepository,
    private val reminders: ReminderScheduler,
) : ViewModel() {
    private val actions = MutableStateFlow(SettingsActions())
    private var noticeId = 0L
    private val loader = LoadController()
    fun retryLoad() = loader.retry()
    val uiState = loader.observe({ SettingsUiState(loadError = true) }) {
        combine(settings.settings, categories.observeCategories(), actions) { prefs, items, events ->
            SettingsUiState(prefs, items, events)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun notify(text: Int, vararg args: Any, openSettings: Boolean = false) {
        actions.update { it.copy(notice = SettingsNotice(++noticeId, text, args.toList(), openSettings)) }
    }

    fun clearNotice(id: Long) = actions.update { if (it.notice?.id == id) it.copy(notice = null) else it }
    fun dismissImport() = actions.update { it.copy(pending = null) }

    fun setReminderEnabled(enabled: Boolean) = perform(R.string.settings_error) { reminders.setEnabled(enabled) }
    fun setReminderTime(time: String) = perform(R.string.settings_error) { reminders.setTime(time) }
    fun refreshReminders() {
        viewModelScope.launch {
            try {
                reminders.ensureScheduled()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                notify(R.string.settings_error)
            }
        }
    }

    fun export(uri: Uri) = perform(R.string.csv_export_error) {
        notify(R.string.csv_exported, backup.export(uri))
    }

    fun read(uri: Uri) = perform(R.string.csv_read_error) {
        val result = backup.read(uri)
        actions.update { it.copy(pending = result) }
    }

    fun importPending() {
        val pending = actions.value.pending ?: return
        actions.update { it.copy(pending = null) }
        perform(R.string.csv_import_error) {
            val result = backup.import(pending)
            notify(R.string.csv_import_done, result.imported, result.duplicates, result.invalid)
        }
    }

    fun saveCategory(category: Category, onSuccess: () -> Unit) = perform(R.string.category_error) {
        try {
            if (category.id == 0L) categories.add(category)
            else check(categories.update(category))
            onSuccess()
        } catch (used: CategoryColorAlreadyInUse) {
            notify(R.string.category_color_in_use, used.existingName)
        } catch (_: IllegalArgumentException) {
            notify(R.string.category_duplicate)
        }
    }

    fun archiveCategory(id: Long, onSuccess: () -> Unit) = perform(R.string.category_error) {
        check(categories.archive(id))
        onSuccess()
    }

    private fun perform(error: Int, block: suspend () -> Unit) {
        if (actions.value.busy) return
        actions.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: NoAvailableCategoryColor) {
                notify(R.string.csv_colors_exhausted)
            } catch (_: Exception) {
                notify(error)
            } finally {
                actions.update { it.copy(busy = false) }
            }
        }
    }
}

class SettingsViewModelFactory(
    private val settings: SettingsStore,
    private val categories: CategoryRepository,
    private val backup: BackupRepository,
    private val reminders: ReminderScheduler,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        SettingsViewModel(settings, categories, backup, reminders) as T
}
