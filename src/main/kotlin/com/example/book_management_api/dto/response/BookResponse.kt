package com.example.book_management_api.dto.response

data class BookResponse(
    val id: Long,
    val title: String,
    val price: Int,
    val published: Boolean,
    val authorIds: List<Long>
)