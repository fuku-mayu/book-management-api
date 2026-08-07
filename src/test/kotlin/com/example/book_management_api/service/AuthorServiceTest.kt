package com.example.book_management_api.service

import com.example.book_management_api.dto.request.AuthorRequest
import com.example.book_management_api.dto.response.BookSummaryResponse
import com.example.book_management_api.exception.ResourceNotFoundException
import com.example.book_management_api.repository.AuthorRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate

class AuthorServiceTest {

    private val authorRepository = mockk<AuthorRepository>()
    private val authorService = AuthorService(authorRepository)

    @Test
    fun `著者を登録できる`() {
        val request = AuthorRequest(name = "著者A", birthDate = LocalDate.of(1900, 2, 1))
        every { authorRepository.insert(request.name, request.birthDate) } returns 1L

        val result = authorService.createAuthor(request)

        assertEquals(1L, result.id)
        assertEquals("著者A", result.name)
        verify(exactly = 1) { authorRepository.insert(request.name, request.birthDate) }
    }

    @Test
    fun `著者を更新できる`() {
        val request = AuthorRequest(name = "著者B", birthDate = LocalDate.of(1900, 2, 1))
        every { authorRepository.existsById(1L) } returns true
        every { authorRepository.update(1L, request.name, request.birthDate) } returns 1

        val result = authorService.updateAuthor(1L, request)

        assertEquals("著者B", result.name)
    }

    @Test
    fun `存在しない著者の更新でResourceNotFoundExceptionが発生する`() {
        val request = AuthorRequest(name = "著者C", birthDate = LocalDate.of(2000, 1, 1))
        every { authorRepository.existsById(999L) } returns false

        assertThrows<ResourceNotFoundException> {
            authorService.updateAuthor(999L, request)
        }
    }

    @Test
    fun `著者に紐づく書籍一覧を取得できる`() {
        val books = listOf(
            BookSummaryResponse(
                id = 1L,
                title = "タイトルA",
                price = java.math.BigDecimal(800),
                publicationStatus = com.example.book_management_api.domain.PublicationStatus.UNPUBLISHED,
            )
        )
        every { authorRepository.existsById(1L) } returns true
        every { authorRepository.findBooksByAuthorId(1L) } returns books

        val result = authorService.getBooksByAuthor(1L)

        assertEquals(1, result.size)
        assertEquals("タイトルA", result[0].title)
    }

    @Test
    fun `存在しない著者の書籍一覧取得でResourceNotFoundExceptionが発生する`() {
        every { authorRepository.existsById(999L) } returns false

        assertThrows<ResourceNotFoundException> {
            authorService.getBooksByAuthor(999L)
        }
    }
}