package com.tulibun.app.domain.model

import java.time.YearMonth

data class Budget(
    val id: Long = 0,
    val month: YearMonth,
    val categoryId: Long? = null,
    val limitAmount: Long,
) {
    init {
        require(id >= 0) { "ID ngân sách không hợp lệ" }
        require(categoryId == null || categoryId > 0) { "Danh mục ngân sách không hợp lệ" }
        require(limitAmount > 0) { "Ngân sách phải lớn hơn 0" }
    }
}
