package com.example.book_management_api.repository

import com.example.book_management_api.domain.PublicationStatus
import com.example.book_management_api.dto.response.AuthorResponse
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.jooq.tables.Authors.Companion.AUTHORS
import com.example.book_management_api.jooq.tables.BookAuthors.Companion.BOOK_AUTHORS
import com.example.book_management_api.jooq.tables.Books.Companion.BOOKS
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDateTime

@Repository
class BookRepository(private val dsl: DSLContext) {

    fun insert(title: String, price: BigDecimal, status: PublicationStatus): Long {
        val record = dsl.insertInto(BOOKS)
            .set(BOOKS.TITLE, title)
            .set(BOOKS.PRICE, price)
            .set(BOOKS.PUBLICATION_STATUS, status.name)
            .returning(BOOKS.ID)
            .fetchOne()
        return requireNotNull(record?.id) { "書籍の登録に失敗しました" }
    }

    fun update(id: Long, title: String, price: BigDecimal, status: PublicationStatus): Int =
        dsl.update(BOOKS)
            .set(BOOKS.TITLE, title)
            .set(BOOKS.PRICE, price)
            .set(BOOKS.PUBLICATION_STATUS, status.name)
            .set(BOOKS.UPDATED_AT, LocalDateTime.now())
            .where(BOOKS.ID.eq(id))
            .execute()

    fun linkAuthors(bookId: Long, authorIds: List<Long>) {
        authorIds.forEach { authorId ->
            dsl.insertInto(BOOK_AUTHORS)
                .set(BOOK_AUTHORS.BOOK_ID, bookId)
                .set(BOOK_AUTHORS.AUTHOR_ID, authorId)
                .execute()
        }
    }

    fun replaceAuthors(bookId: Long, authorIds: List<Long>) {
        dsl.deleteFrom(BOOK_AUTHORS).where(BOOK_AUTHORS.BOOK_ID.eq(bookId)).execute()
        linkAuthors(bookId, authorIds)
    }

    fun findPublicationStatusById(id: Long): PublicationStatus? =
        dsl.select(BOOKS.PUBLICATION_STATUS)
            .from(BOOKS)
            .where(BOOKS.ID.eq(id))
            .fetchOne { requireNotNull(it.value1()) { "publication_statusがnullです" }.let(PublicationStatus::valueOf) }

    fun findById(id: Long): BookResponse? =
        dsl.select(BOOKS.ID, BOOKS.TITLE, BOOKS.PRICE, BOOKS.PUBLICATION_STATUS)
            .from(BOOKS)
            .where(BOOKS.ID.eq(id))
            .fetchOne { r ->
                val bookId = requireNotNull(r.value1()) { "idがnullです" }
                BookResponse(
                    id = bookId,
                    title = requireNotNull(r.value2()) { "titleがnullです" },
                    price = requireNotNull(r.value3()) { "priceがnullです" },
                    publicationStatus = PublicationStatus.valueOf(requireNotNull(r.value4()) { "publication_statusがnullです" }),
                    authors = findAuthorsByBookId(bookId),
                )
            }

    private fun findAuthorsByBookId(bookId: Long): List<AuthorResponse> =
        dsl.select(AUTHORS.ID, AUTHORS.NAME, AUTHORS.BIRTH_DATE)
            .from(AUTHORS)
            .join(BOOK_AUTHORS).on(BOOK_AUTHORS.AUTHOR_ID.eq(AUTHORS.ID))
            .where(BOOK_AUTHORS.BOOK_ID.eq(bookId))
            .fetch { r ->
                AuthorResponse(
                    id = requireNotNull(r.value1()) { "idがnullです" },
                    name = requireNotNull(r.value2()) { "nameがnullです" },
                    birthDate = requireNotNull(r.value3()) { "birthDateがnullです" },
                )
            }
}