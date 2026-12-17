package com.tulibun.app.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val iconKey: String,
    val colorKey: String,
    val type: TransactionType,
    val sortOrder: Int,
    val isArchived: Boolean = false,
) {
    init {
        require(id >= 0) { "ID danh mục không hợp lệ" }
        require(name.isNotBlank()) { "Tên danh mục không được để trống" }
        require(iconKey.isNotBlank()) { "Khóa biểu tượng không được để trống" }
        require(colorKey.isNotBlank()) { "Khóa màu không được để trống" }
    }
}
