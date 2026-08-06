package com.example.book_management_api.repository

import com.example.book_management_api.dto.response.AuthorResponse
import com.example.book_management_api.dto.response.BookResponse
import com.example.book_management_api.domain.PublicationStatus
import com.example.book_management_api.jooq.tables.Authors.Companion.AUTHORS
import com.example.book_management_api.jooq.tables.Books.Companion.BOOKS
import com.example.book_management_api.jooq.tables.BookAuthors.Companion.BOOK_AUTHORS
import org.jooq.DSLContext
import org.jooq.impl.DSL.multiset
import org.jooq.impl.DSL.select
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class AuthorRepository(private val dsl: DSLContext) {

    fun insert(name: String, birthDate: LocalDate): Long =
        dsl.insertInto(AUTHORS)
            .set(AUTHORS.NAME, name)
            .set(AUTHORS.BIRTH_DATE, birthDate)
            .returning(AUTHORS.ID)
            .fetchOne()!!.id!!

    fun update(id: Long, name: String, birthDate: LocalDate): Int =
        dsl.update(AUTHORS)
            .set(AUTHORS.NAME, name)
            .set(AUTHORS.BIRTH_DATE, birthDate)
            .set(AUTHORS.UPDATED_AT, LocalDateTime.now())
            .where(AUTHORS.ID.eq(id))
            .execute()

    fun existsById(id: Long): Boolean =
        dsl.fetchExists(dsl.selectFrom(AUTHORS).where(AUTHORS.ID.eq(id)))

    /** 指定した著者に紐づく書籍一覧を、各書籍の著者情報付きで取得する */
    fun findBooksByAuthorId(authorId: Long): List<BookResponse> =
        dsl.select(
            BOOKS.ID,
            BOOKS.TITLE,
            BOOKS.PRICE,
            BOOKS.PUBLICATION_STATUS,
            multiset(
                select(AUTHORS.ID, AUTHORS.NAME, AUTHORS.BIRTH_DATE)
                    .from(BOOK_AUTHORS)
                    .join(AUTHORS).on(AUTHORS.ID.eq(BOOK_AUTHORS.AUTHOR_ID))
                    .where(BOOK_AUTHORS.BOOK_ID.eq(BOOKS.ID))
            ).`as`("authors").convertFrom { r -> r.map { it.into(AuthorResponse::class.java) } }
        )
            .from(BOOKS)
            .where(
                BOOKS.ID.`in`(
                    select(BOOK_AUTHORS.BOOK_ID)
                        .from(BOOK_AUTHORS)
                        .where(BOOK_AUTHORS.AUTHOR_ID.eq(authorId))
                )
            )
            .fetch { r ->
                BookResponse(
                    id = r.value1()!!,
                    title = r.value2()!!,
                    price = r.value3()!!,
                    publicationStatus = PublicationStatus.valueOf(r.value4()!!),
                    authors = r.value5(),
                )
            }
}