package org.example.precrime

import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

@IntegrationTest
class SecurityIntegrationTest(
    @Autowired private val context: WebApplicationContext,
) {
    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        mockMvc =
            MockMvcBuilders
                .webAppContextSetup(context)
                .apply<DefaultMockMvcBuilder>(springSecurity())
                .build()
    }

    @Test
    fun `login establishes a session protected by csrf`() {
        val bootstrap =
            mockMvc
                .perform(get("/api/user"))
                .andExpect(status().isUnauthorized)
                .andReturn()
        val csrfToken =
            bootstrap.response.getCookie("XSRF-TOKEN")?.value
                ?: error("Expected the CSRF cookie to be set")

        val loginResult =
            mockMvc.perform(
                post("/api/login")
                    .cookie(Cookie("XSRF-TOKEN", csrfToken))
                    .header("X-XSRF-TOKEN", csrfToken)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .param("username", "precog")
                    .param("password", "agatha"),
            )
        loginResult.andExpect(status().isOk)
        val login = loginResult.andReturn()
        val session =
            login.request.getSession(false) as? MockHttpSession
                ?: error("Expected an authenticated session")

        mockMvc
            .perform(get("/api/user").session(session))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.username").value("precog"))

        val forbiddenResult =
            mockMvc.perform(
                post("/api/pre-crime/vision")
                    .session(session)
                    .cookie(Cookie("XSRF-TOKEN", csrfToken))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"),
            )
        forbiddenResult.andExpect(status().isForbidden)

        val logoutResult =
            mockMvc.perform(
                post("/api/logout")
                    .session(session)
                    .cookie(Cookie("XSRF-TOKEN", csrfToken))
                    .header("X-XSRF-TOKEN", csrfToken),
            )
        logoutResult.andExpect(status().isOk)
    }
}
