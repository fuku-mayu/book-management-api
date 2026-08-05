package com.example.book_management_api.dto.response

import com.example.book_management_api.domain.PublicationStatus
import java.math.BigDecimal

data class BookResponse(
    val id: Long,
    val title: String,
    val price: BigDecimal,
    val authors: List<AuthorResponse>,
    val publicationStatus: PublicationStatus,
)