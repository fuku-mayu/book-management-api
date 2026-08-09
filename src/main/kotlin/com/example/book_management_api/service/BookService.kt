package com.example.book_management_api.service

import com.example.book_management_api.domain.PublicationStatus
import com.example.book_management_api.dto.request.BookRequest
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.exception.InvalidPublicationStatusTransitionException
import com.example.book_management_api.exception.ResourceNotFoundException
import com.example.book_management_api.repository.AuthorRepository
import com.example.book_management_api.repository.BookRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BookService(
    private val bookRepository: BookRepository,
    private val authorRepository: AuthorRepository,
) {

    @Transactional
    fun createBook(request: BookRequest): BookResponse {
        validateAuthorsExist(request.authorIds)

        val status = request.publicationStatus ?: PublicationStatus.UNPUBLISHED
        val id = bookRepository.insert(request.title, request.price, status)
        bookRepository.linkAuthors(id, request.authorIds)

        return requireNotNull(bookRepository.findById(id)) { "登録直後の書籍が取得できませんでした: id=$id" }
    }

    @Transactional
    fun updateBook(id: Long, request: BookRequest): BookResponse {
        val currentStatus = bookRepository.findPublicationStatusById(id)
            ?: throw ResourceNotFoundException("存在しない書籍です: id=$id")

        val newStatus = request.publicationStatus ?: currentStatus

        if (currentStatus == PublicationStatus.PUBLISHED && newStatus == PublicationStatus.UNPUBLISHED) {
            throw InvalidPublicationStatusTransitionException()
        }

        validateAuthorsExist(request.authorIds)

        bookRepository.update(id, request.title, request.price, newStatus)
        bookRepository.replaceAuthors(id, request.authorIds)

        return requireNotNull(bookRepository.findById(id)) { "更新直後の書籍が取得できませんでした: id=$id" }
    }

    private fun validateAuthorsExist(authorIds: List<Long>) {
        val existingIds = authorRepository.findExistingIds(authorIds)
        val missingIds = authorIds.toSet() - existingIds
        if (missingIds.isNotEmpty()) {
            throw ResourceNotFoundException("存在しない著者です: id=${missingIds.joinToString(", ")}")
        }
    }
}