package com.tulibun.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tulibun.app.data.db.dao.BudgetDao
import com.tulibun.app.data.db.dao.CategoryDao
import com.tulibun.app.data.db.dao.TransactionDao
import com.tulibun.app.data.db.entity.BudgetEntity
import com.tulibun.app.data.db.entity.CategoryEntity
import com.tulibun.app.data.db.entity.TransactionEntity

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TulibunDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        /** SQLite permits multiple NULL values in a unique index; this enforces one total budget per month. */
        val callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_budgets_month_total " +
                        "ON budgets(month) WHERE categoryId IS NULL",
                )
            }
        }
    }
}
