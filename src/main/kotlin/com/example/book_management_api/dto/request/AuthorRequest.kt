package com.example.book_management_api.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.PastOrPresent
import java.time.LocalDate

data class AuthorRequest(
    @field:NotBlank(message = "著者名は必須です")
    val name: String,

    @field:PastOrPresent(message = "生年月日は現在日以前である必要があります")
    val birthDate: LocalDate,
)