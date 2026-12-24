package com.tulibun.app.data.seed

import com.tulibun.app.data.db.entity.CategoryEntity
import com.tulibun.app.domain.model.TransactionType

object DefaultCategories {
    val all: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Ăn uống", iconKey = "food", colorKey = "apricot", type = TransactionType.EXPENSE.name, sortOrder = 0),
        CategoryEntity(name = "Cà phê", iconKey = "coffee", colorKey = "cocoa", type = TransactionType.EXPENSE.name, sortOrder = 1),
        CategoryEntity(name = "Di chuyển", iconKey = "transport", colorKey = "blue", type = TransactionType.EXPENSE.name, sortOrder = 2),
        CategoryEntity(name = "Mua sắm", iconKey = "shopping", colorKey = "berry", type = TransactionType.EXPENSE.name, sortOrder = 3),
        CategoryEntity(name = "Hóa đơn", iconKey = "bills", colorKey = "leaf", type = TransactionType.EXPENSE.name, sortOrder = 4),
        CategoryEntity(name = "Sức khỏe", iconKey = "health", colorKey = "coral", type = TransactionType.EXPENSE.name, sortOrder = 5),
        CategoryEntity(name = "Giải trí", iconKey = "entertainment", colorKey = "lavender", type = TransactionType.EXPENSE.name, sortOrder = 6),
        CategoryEntity(name = "Tiết kiệm", iconKey = "savings", colorKey = "honey", type = TransactionType.EXPENSE.name, sortOrder = 7),
        CategoryEntity(name = "Giáo dục", iconKey = "education", colorKey = "teal", type = TransactionType.EXPENSE.name, sortOrder = 8),
        CategoryEntity(name = "Quà tặng", iconKey = "gift", colorKey = "plum", type = TransactionType.EXPENSE.name, sortOrder = 9),
        CategoryEntity(name = "Nhà cửa", iconKey = "home", colorKey = "moss", type = TransactionType.EXPENSE.name, sortOrder = 10),
        CategoryEntity(name = "Lương", iconKey = "salary", colorKey = "aqua", type = TransactionType.INCOME.name, sortOrder = 0),
        CategoryEntity(name = "Quà tặng", iconKey = "gift", colorKey = "indigo", type = TransactionType.INCOME.name, sortOrder = 1),
        CategoryEntity(name = "Khác", iconKey = "other", colorKey = "periwinkle", type = TransactionType.INCOME.name, sortOrder = 2),
    )
}
