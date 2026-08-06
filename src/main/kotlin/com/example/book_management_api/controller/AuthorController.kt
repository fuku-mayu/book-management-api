package com.example.book_management_api.controller

import com.example.book_management_api.dto.request.AuthorRequest
import com.example.book_management_api.dto.response.AuthorResponse
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.dto.response.BookSummaryResponse
import com.example.book_management_api.service.AuthorService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/authors")
class AuthorController(private val authorService: AuthorService) {

    @PostMapping
    fun createAuthor(@Valid @RequestBody request: AuthorRequest): ResponseEntity<AuthorResponse> {
        val response = authorService.createAuthor(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @PutMapping("/{id}")
    fun updateAuthor(
        @PathVariable id: Long,
        @Valid @RequestBody request: AuthorRequest,
    ): ResponseEntity<AuthorResponse> {
        val response = authorService.updateAuthor(id, request)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{id}/books")
    fun getBooksByAuthor(@PathVariable id: Long): ResponseEntity<List<BookSummaryResponse>> {
        val response = authorService.getBooksByAuthor(id)
        return ResponseEntity.ok(response)
    }
}