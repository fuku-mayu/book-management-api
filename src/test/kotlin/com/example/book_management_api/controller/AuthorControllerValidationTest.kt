package com.example.book_management_api.controller

import com.example.book_management_api.service.AuthorService
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import java.time.LocalDate

@WebMvcTest(AuthorController::class)
class AuthorControllerValidationTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @TestConfiguration
    class MockConfig {
        @Bean
        fun authorService(): AuthorService = mockk(relaxed = true)
    }

    @Test
    fun `名前が空だと400が返る`() {
        val requestBody = """{"name": "", "birthDate": "1990-01-01"}"""

        mockMvc.post("/authors") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `生年月日が未来日だと400が返る`() {
        val requestBody = """{"name": "テスト太郎", "birthDate": "${LocalDate.now().plusDays(1)}"}"""

        mockMvc.post("/authors") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `生年月日が現在日であれば登録できる`() {
        val requestBody = """{"name": "テスト太郎", "birthDate": "${LocalDate.now()}"}"""

        mockMvc.post("/authors") {
            contentType = MediaType.APPLICATION_JSON
            content = requestBody
        }.andExpect {
            status { isCreated() }
        }
    }
}