package com.tulibun.app.data.repository

import com.tulibun.app.data.db.dao.CategoryDao
import com.tulibun.app.data.db.dao.TransactionDao
import com.tulibun.app.domain.MonthStats
import com.tulibun.app.domain.calculateMonthStats
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
) {
    fun observeAll(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { entities -> entities.map { it.toDomain() } }.flowOn(Dispatchers.IO)

    fun observeMonth(month: YearMonth, zoneId: ZoneId): Flow<List<Transaction>> =
        transactionDao.observeInRange(monthStart(month, zoneId), monthStart(month.plusMonths(1), zoneId))
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    suspend fun findById(id: Long): Transaction? = withContext(Dispatchers.IO) {
        transactionDao.findById(id)?.toDomain()
    }

    suspend fun hasInRange(start: Long, endExclusive: Long): Boolean = withContext(Dispatchers.IO) {
        transactionDao.countInRange(start, endExclusive) > 0
    }

    suspend fun add(transaction: Transaction): Long = withContext(Dispatchers.IO) {
        require(transaction.id == 0L) { "Giao dịch mới không được có ID" }
        requireActiveMatchingCategory(transaction)
        transactionDao.insert(transaction.toEntity())
    }

    suspend fun update(transaction: Transaction): Boolean = withContext(Dispatchers.IO) {
        require(transaction.id > 0) { "Giao dịch chưa được lưu" }
        val previous = transactionDao.findById(transaction.id)?.toDomain() ?: return@withContext false
        requireMatchingCategory(transaction, allowArchived = previous.categoryId == transaction.categoryId)
        transactionDao.update(transaction.toEntity()) > 0
    }

    suspend fun delete(id: Long): Boolean = withContext(Dispatchers.IO) {
        require(id > 0) { "ID giao dịch không hợp lệ" }
        transactionDao.deleteById(id) > 0
    }

    suspend fun restoreDeleted(transaction: Transaction) = withContext(Dispatchers.IO) {
        require(transaction.id > 0) { "Giao dịch cần khôi phục không hợp lệ" }
        transactionDao.insert(transaction.toEntity())
    }

    suspend fun getMonthStats(month: YearMonth, zoneId: ZoneId): MonthStats = withContext(Dispatchers.IO) {
        val currentTransactions = transactionDao.getInRange(monthStart(month, zoneId), monthStart(month.plusMonths(1), zoneId))
        val previousTransactions = transactionDao.getInRange(monthStart(month.minusMonths(1), zoneId), monthStart(month, zoneId))
        val previousExpenses = previousTransactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE.name }
            .fold(0L) { total, transaction -> Math.addExact(total, transaction.amount) }
        calculateMonthStats(currentTransactions.map { it.toDomain() }, month, zoneId, previousExpenses)
    }

    private suspend fun requireActiveMatchingCategory(transaction: Transaction) {
        requireMatchingCategory(transaction, allowArchived = false)
    }

    private suspend fun requireMatchingCategory(transaction: Transaction, allowArchived: Boolean) {
        val category = categoryDao.findById(transaction.categoryId)
            ?: throw IllegalArgumentException("Danh mục không tồn tại")
        require(!category.isArchived || allowArchived) { "Danh mục đã được ẩn" }
        require(category.type == transaction.type.name) { "Loại giao dịch không khớp danh mục" }
    }

    private fun monthStart(month: YearMonth, zoneId: ZoneId): Long =
        month.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
}
