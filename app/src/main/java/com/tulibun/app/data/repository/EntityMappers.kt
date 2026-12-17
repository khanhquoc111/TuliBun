package com.tulibun.app.data.repository

import com.tulibun.app.data.db.entity.BudgetEntity
import com.tulibun.app.data.db.entity.CategoryEntity
import com.tulibun.app.data.db.entity.TransactionEntity
import com.tulibun.app.domain.model.Budget
import com.tulibun.app.domain.model.Category
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.domain.model.TransactionType
import java.time.YearMonth

internal fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    colorKey = colorKey,
    type = TransactionType.valueOf(type),
    sortOrder = sortOrder,
    isArchived = isArchived,
)

internal fun Category.toEntity() = CategoryEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    colorKey = colorKey,
    type = type.name,
    sortOrder = sortOrder,
    isArchived = isArchived,
)

internal fun TransactionEntity.toDomain() = Transaction(
    id = id,
    type = TransactionType.valueOf(type),
    amount = amount,
    categoryId = categoryId,
    note = note,
    occurredAt = occurredAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun Transaction.toEntity() = TransactionEntity(
    id = id,
    type = type.name,
    amount = amount,
    categoryId = categoryId,
    note = note,
    occurredAt = occurredAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun BudgetEntity.toDomain() = Budget(
    id = id,
    month = YearMonth.parse(month),
    categoryId = categoryId,
    limitAmount = limitAmount,
)

internal fun Budget.toEntity() = BudgetEntity(
    id = id,
    month = month.toString(),
    categoryId = categoryId,
    limitAmount = limitAmount,
)
