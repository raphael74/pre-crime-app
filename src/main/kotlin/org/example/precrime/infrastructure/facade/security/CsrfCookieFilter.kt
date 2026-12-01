package org.example.precrime.infrastructure.facade.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.web.csrf.DeferredCsrfToken
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Makes Spring Security's deferred CSRF token available to JavaScript on every response,
 * so the SPA can send it back in the X-XSRF-TOKEN header on its first unsafe request.
 */
class CsrfCookieFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val deferredToken = request.getAttribute(DeferredCsrfToken::class.java.name) as? DeferredCsrfToken
        deferredToken?.get()
        filterChain.doFilter(request, response)
    }
}
