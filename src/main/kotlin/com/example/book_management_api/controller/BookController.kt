package com.example.book_management_api.controller

import com.example.book_management_api.dto.request.BookRequest
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.service.BookService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/books")
class BookController(private val bookService: BookService) {

    @PostMapping
    fun createBook(@Valid @RequestBody request: BookRequest): ResponseEntity<BookResponse> {
        val response = bookService.createBook(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @PutMapping("/{id}")
    fun updateBook(
        @PathVariable id: Long,
        @Valid @RequestBody request: BookRequest,
    ): ResponseEntity<BookResponse> {
        val response = bookService.updateBook(id, request)
        return ResponseEntity.ok(response)
    }
}