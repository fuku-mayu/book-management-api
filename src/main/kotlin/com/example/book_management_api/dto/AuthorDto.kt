package com.example.book_management_api.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.PastOrPresent
import java.time.LocalDate

// 登録・更新時のリクエスト用
data class AuthorRequest(
    @field:NotBlank(message = "著者名は必須です")
    val name: String,

    @field:PastOrPresent(message = "生年月日は本日以前の日付を指定してください")
    val birthDate: LocalDate?
)

// レスポンス用
data class AuthorResponse(
    val id: Long,
    val name: String,
    val birthDate: LocalDate?
)
