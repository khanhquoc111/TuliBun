package com.tulibun.app.data.repository

import com.tulibun.app.data.db.dao.BudgetDao
import com.tulibun.app.domain.model.Budget
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BudgetRepository(private val budgetDao: BudgetDao) {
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

    suspend fun inheritPreviousMonthIfMissing(month: YearMonth): Boolean = withContext(Dispatchers.IO) {
        budgetDao.inheritIfEmpty(month.toString(), month.minusMonths(1).toString())
    }
}
