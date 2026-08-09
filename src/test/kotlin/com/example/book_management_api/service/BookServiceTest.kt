package com.example.book_management_api.service

import com.example.book_management_api.domain.PublicationStatus
import com.example.book_management_api.dto.request.BookRequest
import com.example.book_management_api.dto.response.AuthorResponse
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.exception.InvalidPublicationStatusTransitionException
import com.example.book_management_api.exception.ResourceNotFoundException
import com.example.book_management_api.repository.AuthorRepository
import com.example.book_management_api.repository.BookRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.just
import io.mockk.Runs
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal

class BookServiceTest {

    private val bookRepository = mockk<BookRepository>()
    private val authorRepository = mockk<AuthorRepository>()
    private val bookService = BookService(bookRepository, authorRepository)

    private fun sampleBookResponse(status: PublicationStatus) = BookResponse(
        id = 1L,
        title = "タイトルA",
        price = BigDecimal(800),
        publicationStatus = status,
        authors = listOf(AuthorResponse(1L, "著者A", java.time.LocalDate.of(1900, 2, 1))),
    )

    @Test
    fun `書籍を登録できる`() {
        val request = BookRequest(title = "タイトルA", price = BigDecimal(800), authorIds = listOf(1L))
        every { authorRepository.findExistingIds(listOf(1L)) } returns setOf(1L)
        every { bookRepository.insert(any(), any(), any()) } returns 1L
        every { bookRepository.linkAuthors(1L, listOf(1L)) } just Runs
        every { bookRepository.findById(1L) } returns sampleBookResponse(PublicationStatus.UNPUBLISHED)

        val result = bookService.createBook(request)

        assertEquals("タイトルA", result.title)
    }

    @Test
    fun `存在しない著者を指定した場合ResourceNotFoundExceptionが発生する`() {
        val request = BookRequest(title = "タイトルA", price = BigDecimal(800), authorIds = listOf(999L))
        every { authorRepository.findExistingIds(listOf(999L)) } returns emptySet()

        assertThrows<ResourceNotFoundException> {
            bookService.createBook(request)
        }
    }

    @Test
    fun `出版済みの書籍を未出版に変更しようとするとInvalidPublicationStatusTransitionExceptionが発生する`() {
        val request = BookRequest(
            title = "タイトルA",
            price = BigDecimal(800),
            authorIds = listOf(1L),
            publicationStatus = PublicationStatus.UNPUBLISHED,
        )
        every { bookRepository.findPublicationStatusById(1L) } returns PublicationStatus.PUBLISHED

        assertThrows<InvalidPublicationStatusTransitionException> {
            bookService.updateBook(1L, request)
        }
    }

    @Test
    fun `未出版から出版済みへの変更はできる`() {
        val request = BookRequest(
            title = "タイトルA",
            price = BigDecimal(800),
            authorIds = listOf(1L),
            publicationStatus = PublicationStatus.PUBLISHED,
        )
        every { bookRepository.findPublicationStatusById(1L) } returns PublicationStatus.UNPUBLISHED
        every { authorRepository.findExistingIds(listOf(1L)) } returns setOf(1L)
        every { bookRepository.update(any(), any(), any(), any()) } returns 1
        every { bookRepository.replaceAuthors(1L, listOf(1L)) } just Runs
        every { bookRepository.findById(1L) } returns sampleBookResponse(PublicationStatus.PUBLISHED)

        val result = bookService.updateBook(1L, request)

        assertEquals(PublicationStatus.PUBLISHED, result.publicationStatus)
    }

    @Test
    fun `存在しない書籍の更新でResourceNotFoundExceptionが発生する`() {
        val request = BookRequest(title = "タイトルA", price = BigDecimal(800), authorIds = listOf(1L))
        every { bookRepository.findPublicationStatusById(999L) } returns null

        assertThrows<ResourceNotFoundException> {
            bookService.updateBook(999L, request)
        }
    }
}