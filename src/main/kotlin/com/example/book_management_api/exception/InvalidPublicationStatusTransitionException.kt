package com.example.book_management_api.exception

class InvalidPublicationStatusTransitionException(
    message: String = "出版済みの書籍を未出版に戻すことはできません",
) : RuntimeException(message)
