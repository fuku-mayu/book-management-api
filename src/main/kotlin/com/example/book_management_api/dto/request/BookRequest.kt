package com.example.book_management_api.dto.request

import com.example.book_management_api.domain.PublicationStatus
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import java.math.BigDecimal

data class BookRequest(
    @field:NotBlank(message = "タイトルは必須です")
    val title: String,

    @field:DecimalMin(value = "0", message = "価格は0以上である必要があります")
    val price: BigDecimal,

    @field:NotEmpty(message = "著者は最低1人必要です")
    val authorIds: List<Long>,

    val publicationStatus: PublicationStatus = PublicationStatus.UNPUBLISHED,
)