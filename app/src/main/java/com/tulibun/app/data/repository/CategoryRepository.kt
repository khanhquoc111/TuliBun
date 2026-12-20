package com.tulibun.app.data.repository

import com.tulibun.app.data.db.dao.CategoryDao
import com.tulibun.app.data.prefs.SettingsStore
import com.tulibun.app.data.seed.DefaultCategories
import com.tulibun.app.domain.model.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Locale

class CategoryRepository(
    private val categoryDao: CategoryDao,
    private val settingsStore: SettingsStore,
) {
    fun observeCategories(includeArchived: Boolean = false): Flow<List<Category>> =
        categoryDao.observeAll(includeArchived).map { entities -> entities.map { it.toDomain() } }.flowOn(Dispatchers.IO)

    suspend fun findById(id: Long): Category? = withContext(Dispatchers.IO) {
        categoryDao.findById(id)?.toDomain()
    }

    suspend fun add(category: Category): Category = withContext(Dispatchers.IO) {
        require(category.id == 0L) { "Danh mục mới không được có ID" }
        val all = categoryDao.getAll()
        require(all.none { it.type == category.type.name && categoryNameKey(it.name) == categoryNameKey(category.name) }) {
            "Tên danh mục đã tồn tại"
        }
        val nextOrder = (all.filter { it.type == category.type.name }.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val newCategory = category.copy(sortOrder = nextOrder)
        newCategory.copy(id = categoryDao.insert(newCategory.toEntity()))
    }

    suspend fun update(category: Category): Boolean = withContext(Dispatchers.IO) {
        require(category.id > 0) { "Danh mục chưa được lưu" }
        require(categoryDao.getAll().none {
            it.id != category.id && it.type == category.type.name && categoryNameKey(it.name) == categoryNameKey(category.name)
        }) { "Tên danh mục đã tồn tại" }
        categoryDao.update(category.toEntity()) > 0
    }

    suspend fun archive(id: Long): Boolean = withContext(Dispatchers.IO) {
        require(id > 0) { "ID danh mục không hợp lệ" }
        categoryDao.archiveById(id) > 0
    }

    suspend fun seedDefaultsIfNeeded() = withContext(Dispatchers.IO) {
        if (settingsStore.settings.first().seededDefaults) return@withContext
        categoryDao.insertDefaults(DefaultCategories.all)
        settingsStore.markDefaultsSeeded()
    }
}

internal fun categoryNameKey(name: String): String = name.trim().lowercase(Locale.ROOT)
