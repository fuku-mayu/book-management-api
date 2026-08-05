package com.example.book_management_api.dto.request

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class CreateBookRequest(

    @field:NotBlank(message = "タイトルは必須です")
    val title: String,

    @field:Min(value = 0, message = "価格は0以上で入力してください")
    val price: Int,

    val published: Boolean,

    @field:NotEmpty(message = "著者を1人以上指定してください")
    val authorIds: List<Long>
)