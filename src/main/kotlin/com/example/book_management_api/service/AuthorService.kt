package com.example.book_management_api.service

import com.example.book_management_api.dto.request.AuthorRequest
import com.example.book_management_api.dto.response.AuthorResponse
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.dto.response.BookSummaryResponse
import com.example.book_management_api.exception.ResourceNotFoundException
import com.example.book_management_api.repository.AuthorRepository
import org.springframework.stereotype.Service

@Service
class AuthorService(private val authorRepository: AuthorRepository) {

    fun createAuthor(request: AuthorRequest): AuthorResponse {
        val id = authorRepository.insert(request.name, request.birthDate)
        return AuthorResponse(id, request.name, request.birthDate)
    }

    fun updateAuthor(id: Long, request: AuthorRequest): AuthorResponse {
        if (!authorRepository.existsById(id)) {
            throw ResourceNotFoundException("存在しない著者です: id=$id")
        }
        authorRepository.update(id, request.name, request.birthDate)
        return AuthorResponse(id, request.name, request.birthDate)
    }

    fun getBooksByAuthor(id: Long): List<BookSummaryResponse> {
        if (!authorRepository.existsById(id)) {
            throw ResourceNotFoundException("存在しない著者です: id=$id")
        }
        return authorRepository.findBooksByAuthorId(id)
    }
}