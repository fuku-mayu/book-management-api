package com.example.book_management_api.controller

import com.example.book_management_api.service.BookService
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post

@WebMvcTest(BookController::class)
class BookControllerValidationTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @TestConfiguration
    class MockConfig {
        @Bean
        fun bookService(): BookService = mockk(relaxed = true)
    }

    @Test
    fun `タイトルが空だと400が返る`() {
        val requestBody = """{"title": "", "price": 800, "authorIds": [1]}"""

        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `価格が負数だと400が返る`() {
        val requestBody = """{"title": "タイトルA", "price": -1, "authorIds": [1]}"""

        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `価格が0だと登録できる`() {
        val requestBody = """{"title": "タイトルA", "price": 0, "authorIds": [1]}"""

        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isCreated() }
        }
    }

    @Test
    fun `著者が0人だと400が返る`() {
        val requestBody = """{"title": "タイトルA", "price": 800, "authorIds": []}"""

        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isBadRequest() }
        }
    }
}