package com.example.book_management_api.exception

import java.time.LocalDateTime

// エラー発生時に一律で返すレスポンス
data class ErrorResponse(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val error: String,
    val message: String,
    val details: List<String>? = null // バリデーションエラーの詳細メッセージを詰める
)
