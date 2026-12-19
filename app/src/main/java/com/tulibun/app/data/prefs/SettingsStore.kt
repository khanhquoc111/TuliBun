package com.tulibun.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.tulibunSettingsDataStore by preferencesDataStore(name = "tulibun_settings")

data class AppSettings(
    val reminderEnabled: Boolean = true,
    val reminderTime: String = "20:00",
    val seededDefaults: Boolean = false,
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderTime = stringPreferencesKey("reminder_time")
        val seededDefaults = booleanPreferencesKey("seeded_defaults")
        val openedBudgetMonths = stringSetPreferencesKey("opened_budget_months")
    }

    val settings: Flow<AppSettings> = context.tulibunSettingsDataStore.data.map { preferences ->
        AppSettings(
            reminderEnabled = preferences[Keys.reminderEnabled] ?: true,
            reminderTime = preferences[Keys.reminderTime] ?: "20:00",
            seededDefaults = preferences[Keys.seededDefaults] ?: false,
        )
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.tulibunSettingsDataStore.edit { it[Keys.reminderEnabled] = enabled }
    }

    suspend fun setReminderTime(time: String) {
        require(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d").matches(time)) { "Giờ nhắc phải theo định dạng HH:mm" }
        context.tulibunSettingsDataStore.edit { it[Keys.reminderTime] = time }
    }

    suspend fun markDefaultsSeeded() {
        context.tulibunSettingsDataStore.edit { it[Keys.seededDefaults] = true }
    }

    suspend fun wasBudgetMonthOpened(month: String): Boolean =
        context.tulibunSettingsDataStore.data.map { month in (it[Keys.openedBudgetMonths] ?: emptySet()) }
            .first()

    suspend fun markBudgetMonthOpened(month: String) {
        context.tulibunSettingsDataStore.edit {
            it[Keys.openedBudgetMonths] = (it[Keys.openedBudgetMonths] ?: emptySet()) + month
        }
    }
}
