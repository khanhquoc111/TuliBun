package com.tulibun.app.data.repository

import com.tulibun.app.data.db.dao.BudgetDao
import com.tulibun.app.data.prefs.SettingsStore
import com.tulibun.app.domain.model.Budget
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class BudgetRepository(private val budgetDao: BudgetDao, private val settings: SettingsStore) {
    private val openingMonth = Mutex()
    fun observeForMonth(month: YearMonth): Flow<List<Budget>> =
        budgetDao.observeByMonth(month.toString()).map { entities -> entities.map { it.toDomain() } }.flowOn(Dispatchers.IO)

    suspend fun findForMonth(month: YearMonth): List<Budget> = withContext(Dispatchers.IO) {
        budgetDao.getByMonth(month.toString()).map { it.toDomain() }
    }

    suspend fun save(month: YearMonth, categoryId: Long?, limitAmount: Long): Long = withContext(Dispatchers.IO) {
        require(limitAmount > 0) { "Ngân sách phải lớn hơn 0" }
        require(categoryId == null || categoryId > 0) { "Danh mục ngân sách không hợp lệ" }
        budgetDao.save(month.toString(), categoryId, limitAmount)
    }

    suspend fun openMonth(month: YearMonth) = withContext(Dispatchers.IO) {
        openingMonth.withLock {
            if (!settings.wasBudgetMonthOpened(month.toString())) {
                budgetDao.inheritIfEmpty(month.toString(), month.minusMonths(1).toString())
                settings.markBudgetMonthOpened(month.toString())
            }
        }
    }

    suspend fun deleteCategory(month: YearMonth, categoryId: Long): Boolean = withContext(Dispatchers.IO) {
        require(categoryId > 0)
        budgetDao.deleteCategoryBudget(month.toString(), categoryId) > 0
    }
}
