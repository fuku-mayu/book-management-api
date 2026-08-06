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

    fun insert(title: String, price: BigDecimal, status: PublicationStatus): Long =
        dsl.insertInto(BOOKS)
            .set(BOOKS.TITLE, title)
            .set(BOOKS.PRICE, price)
            .set(BOOKS.PUBLICATION_STATUS, status.name)
            .returning(BOOKS.ID)
            .fetchOne()!!.id!!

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
            .fetchOne { PublicationStatus.valueOf(it.value1()!!) }

    fun findById(id: Long): BookResponse? =
        dsl.select(BOOKS.ID, BOOKS.TITLE, BOOKS.PRICE, BOOKS.PUBLICATION_STATUS)
            .from(BOOKS)
            .where(BOOKS.ID.eq(id))
            .fetchOne { r ->
                BookResponse(
                    id = r.value1()!!,
                    title = r.value2()!!,
                    price = r.value3()!!,
                    publicationStatus = PublicationStatus.valueOf(r.value4()!!),
                    authors = findAuthorsByBookId(r.value1()!!),
                )
            }

    private fun findAuthorsByBookId(bookId: Long): List<AuthorResponse> =
        dsl.select(AUTHORS.ID, AUTHORS.NAME, AUTHORS.BIRTH_DATE)
            .from(AUTHORS)
            .join(BOOK_AUTHORS).on(BOOK_AUTHORS.AUTHOR_ID.eq(AUTHORS.ID))
            .where(BOOK_AUTHORS.BOOK_ID.eq(bookId))
            .fetch { r -> AuthorResponse(id = r.value1()!!, name = r.value2()!!, birthDate = r.value3()!!) }
}