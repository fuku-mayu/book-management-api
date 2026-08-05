package com.example.book_management_api.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.PastOrPresent
import java.time.LocalDate

data class UpdateAuthorRequest(

    @field:NotBlank(message = "著者名は必須です")
    val name: String,

    @field:PastOrPresent(message = "生年月日は本日以前の日付を指定してください")
    val birthDate: LocalDate?
)