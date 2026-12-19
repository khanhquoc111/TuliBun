package com.tulibun.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tulibun.app.data.db.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE month = :month ORDER BY categoryId")
    fun observeByMonth(month: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE month = :month ORDER BY categoryId")
    suspend fun getByMonth(month: String): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE month = :month AND categoryId IS :categoryId LIMIT 1")
    suspend fun findByScope(month: String, categoryId: Long?): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(budget: BudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(budgets: List<BudgetEntity>): List<Long>

    @Update
    suspend fun update(budget: BudgetEntity): Int

    @Query("DELETE FROM budgets WHERE month = :month AND categoryId = :categoryId")
    suspend fun deleteCategoryBudget(month: String, categoryId: Long): Int

    @Transaction
    suspend fun save(month: String, categoryId: Long?, limitAmount: Long): Long {
        val existing = findByScope(month, categoryId)
        return if (existing == null) {
            insert(BudgetEntity(month = month, categoryId = categoryId, limitAmount = limitAmount))
        } else {
            update(existing.copy(limitAmount = limitAmount))
            existing.id
        }
    }

    @Transaction
    suspend fun inheritIfEmpty(month: String, previousMonth: String): Boolean {
        if (getByMonth(month).isNotEmpty()) return false
        val previous = getByMonth(previousMonth)
        if (previous.isEmpty()) return false
        insertAll(previous.map { it.copy(id = 0, month = month) })
        return true
    }
}
