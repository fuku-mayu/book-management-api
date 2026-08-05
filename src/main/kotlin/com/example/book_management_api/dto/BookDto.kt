package com.example.book_management_api.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

// 登録・更新時のリクエスト用
data class BookRequest(
    @field:NotBlank(message = "タイトルは必須です")
    val title: String,

    @field:Min(value = 0, message = "価格は0円以上で指定してください")
    val price: Int,

    @field:NotEmpty(message = "著者は最低1人指定してください")
    val authorIds: List<Long> // 紐づける著者のIDリスト
)

// レスポンス用（紐づく著者情報もリストで含める）
data class BookResponse(
    val id: Long,
    val title: String,
    val price: Int,
    val authors: List<AuthorResponse>
)
