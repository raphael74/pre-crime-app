package org.example.precrime

import jakarta.servlet.http.Cookie
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.not
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpSession
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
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
                .andExpect(header().string("Content-Security-Policy", containsString("base-uri 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("object-src 'none'")))
                .andExpect(header().string("Content-Security-Policy", not(containsString("unsafe-inline"))))
                .andExpect(header().string("X-XSS-Protection", "0"))
                .andExpect(header().string("Cross-Origin-Embedder-Policy", "require-corp"))
                .andReturn()
        val csrfCookie =
            bootstrap.response.getCookie("XSRF-TOKEN")
                ?: error("Expected the CSRF cookie to be set")
        assert(csrfCookie.isHttpOnly) { "Expected XSRF-TOKEN cookie to be HttpOnly" }
        assert(csrfCookie.getAttribute("SameSite") == "Strict") {
            "Expected XSRF-TOKEN cookie SameSite=Strict, got ${csrfCookie.getAttribute("SameSite")}"
        }
        val csrfToken =
            bootstrap.response.getHeader("X-CSRF-TOKEN")
                ?: error("Expected the CSRF token response header to be set")
        assert(csrfToken == csrfCookie.value) { "Expected the response header and cookie to carry the same token" }

        val loginResult =
            mockMvc.perform(
                post("/api/login")
                    .cookie(csrfCookie)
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
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"),
            )
        forbiddenResult.andExpect(status().isForbidden)

        val logoutResult =
            mockMvc.perform(
                post("/api/logout")
                    .session(session)
                    .cookie(csrfCookie)
                    .header("X-XSRF-TOKEN", csrfToken),
            )
        logoutResult.andExpect(status().isOk)
    }

    @Test
    fun `disallowed http methods on api are denied`() {
        val bootstrap =
            mockMvc
                .perform(get("/api/user"))
                .andExpect(status().isUnauthorized)
                .andReturn()
        val csrfCookie =
            bootstrap.response.getCookie("XSRF-TOKEN")
                ?: error("Expected the CSRF cookie to be set")
        val csrfToken =
            bootstrap.response.getHeader("X-CSRF-TOKEN")
                ?: error("Expected the CSRF token response header to be set")

        val login =
            mockMvc
                .perform(
                    post("/api/login")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "precog")
                        .param("password", "agatha"),
                ).andExpect(status().isOk)
                .andReturn()
        val session =
            login.request.getSession(false) as? MockHttpSession
                ?: error("Expected an authenticated session")

        mockMvc
            .perform(
                patch("/api/login")
                    .session(session)
                    .cookie(csrfCookie)
                    .header("X-XSRF-TOKEN", csrfToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"foo":"bar"}"""),
            ).andExpect(status().isNotFound)

        mockMvc
            .perform(
                put("/api/login")
                    .session(session)
                    .cookie(csrfCookie)
                    .header("X-XSRF-TOKEN", csrfToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"foo":"bar"}"""),
            ).andExpect(status().isNotFound)
    }
}
