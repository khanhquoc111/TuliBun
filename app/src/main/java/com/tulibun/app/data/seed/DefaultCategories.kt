package com.tulibun.app.data.seed

import com.tulibun.app.data.db.entity.CategoryEntity
import com.tulibun.app.domain.model.TransactionType

object DefaultCategories {
    val all: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Ăn uống", iconKey = "food", colorKey = "pink", type = TransactionType.EXPENSE.name, sortOrder = 0),
        CategoryEntity(name = "Cà phê", iconKey = "coffee", colorKey = "cream", type = TransactionType.EXPENSE.name, sortOrder = 1),
        CategoryEntity(name = "Di chuyển", iconKey = "transport", colorKey = "lavender", type = TransactionType.EXPENSE.name, sortOrder = 2),
        CategoryEntity(name = "Mua sắm", iconKey = "shopping", colorKey = "pink", type = TransactionType.EXPENSE.name, sortOrder = 3),
        CategoryEntity(name = "Hóa đơn", iconKey = "bills", colorKey = "green", type = TransactionType.EXPENSE.name, sortOrder = 4),
        CategoryEntity(name = "Sức khỏe", iconKey = "health", colorKey = "pink", type = TransactionType.EXPENSE.name, sortOrder = 5),
        CategoryEntity(name = "Giải trí", iconKey = "entertainment", colorKey = "lavender", type = TransactionType.EXPENSE.name, sortOrder = 6),
        CategoryEntity(name = "Tiết kiệm", iconKey = "savings", colorKey = "green", type = TransactionType.EXPENSE.name, sortOrder = 7),
        CategoryEntity(name = "Giáo dục", iconKey = "education", colorKey = "cream", type = TransactionType.EXPENSE.name, sortOrder = 8),
        CategoryEntity(name = "Quà tặng", iconKey = "gift", colorKey = "pink", type = TransactionType.EXPENSE.name, sortOrder = 9),
        CategoryEntity(name = "Nhà cửa", iconKey = "home", colorKey = "cream", type = TransactionType.EXPENSE.name, sortOrder = 10),
        CategoryEntity(name = "Lương", iconKey = "salary", colorKey = "green", type = TransactionType.INCOME.name, sortOrder = 0),
        CategoryEntity(name = "Quà tặng", iconKey = "gift", colorKey = "pink", type = TransactionType.INCOME.name, sortOrder = 1),
        CategoryEntity(name = "Khác", iconKey = "other", colorKey = "lavender", type = TransactionType.INCOME.name, sortOrder = 2),
    )
}
