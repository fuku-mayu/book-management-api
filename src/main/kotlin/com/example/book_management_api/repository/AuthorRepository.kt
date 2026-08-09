package com.example.book_management_api.repository

import com.example.book_management_api.domain.PublicationStatus
import com.example.book_management_api.dto.response.BookSummaryResponse
import com.example.book_management_api.jooq.tables.Authors.Companion.AUTHORS
import com.example.book_management_api.jooq.tables.Books.Companion.BOOKS
import com.example.book_management_api.jooq.tables.BookAuthors.Companion.BOOK_AUTHORS
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class AuthorRepository(private val dsl: DSLContext) {

    fun insert(name: String, birthDate: LocalDate): Long {
        val record = dsl.insertInto(AUTHORS)
            .set(AUTHORS.NAME, name)
            .set(AUTHORS.BIRTH_DATE, birthDate)
            .returning(AUTHORS.ID)
            .fetchOne()
        return requireNotNull(record?.id) { "著者の登録に失敗しました" }
    }

    fun update(id: Long, name: String, birthDate: LocalDate): Int =
        dsl.update(AUTHORS)
            .set(AUTHORS.NAME, name)
            .set(AUTHORS.BIRTH_DATE, birthDate)
            .set(AUTHORS.UPDATED_AT, LocalDateTime.now())
            .where(AUTHORS.ID.eq(id))
            .execute()

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectFrom(AUTHORS).where(AUTHORS.ID.eq(id)))

    fun findExistingIds(ids: List<Long>): Set<Long> =
        dsl.select(AUTHORS.ID)
            .from(AUTHORS)
            .where(AUTHORS.ID.`in`(ids))
            .fetchSet { requireNotNull(it.value1()) { "idがnullです" } }

    fun findBooksByAuthorId(authorId: Long): List<BookSummaryResponse> =
        dsl.select(BOOKS.ID, BOOKS.TITLE, BOOKS.PRICE, BOOKS.PUBLICATION_STATUS)
            .from(BOOKS)
            .join(BOOK_AUTHORS).on(BOOK_AUTHORS.BOOK_ID.eq(BOOKS.ID))
            .where(BOOK_AUTHORS.AUTHOR_ID.eq(authorId))
            .fetch { r ->
                BookSummaryResponse(
                    id = requireNotNull(r.value1()) { "idがnullです" },
                    title = requireNotNull(r.value2()) { "titleがnullです" },
                    price = requireNotNull(r.value3()) { "priceがnullです" },
                    publicationStatus = PublicationStatus.valueOf(requireNotNull(r.value4()) { "publication_statusがnullです" }),
                )
            }
}