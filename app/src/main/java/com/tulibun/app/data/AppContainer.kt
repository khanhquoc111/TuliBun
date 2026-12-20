package com.tulibun.app.data

import android.content.Context
import androidx.room.Room
import com.tulibun.app.data.db.TulibunDatabase
import com.tulibun.app.data.prefs.SettingsStore
import com.tulibun.app.data.repository.BudgetRepository
import com.tulibun.app.data.repository.BackupRepository
import com.tulibun.app.data.repository.CategoryRepository
import com.tulibun.app.data.repository.TransactionRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = Room.databaseBuilder(
        appContext,
        TulibunDatabase::class.java,
        "tulibun.db",
    )
        .addCallback(TulibunDatabase.callback)
        .build()

    val settingsStore = SettingsStore(appContext)
    val categoryRepository = CategoryRepository(database.categoryDao(), settingsStore)
    val transactionRepository = TransactionRepository(database.transactionDao(), database.categoryDao())
    val budgetRepository = BudgetRepository(database.budgetDao(), settingsStore)
    val backupRepository = BackupRepository(database, appContext.contentResolver)
    val reminderScheduler = com.tulibun.app.reminder.ReminderScheduler(appContext, settingsStore)

}
