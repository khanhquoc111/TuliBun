package com.tulibun.app.domain.model

data class Transaction(
    val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    val categoryId: Long,
    val note: String? = null,
    val occurredAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id >= 0) { "ID giao dịch không hợp lệ" }
        require(amount > 0) { "Số tiền phải lớn hơn 0" }
        require(categoryId > 0) { "Danh mục giao dịch không hợp lệ" }
    }
}
