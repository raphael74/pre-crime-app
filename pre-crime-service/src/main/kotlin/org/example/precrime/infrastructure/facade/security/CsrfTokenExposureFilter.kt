package org.example.precrime.infrastructure.facade.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.security.web.csrf.DeferredCsrfToken
import org.springframework.web.filter.OncePerRequestFilter

/** Exposes the CSRF token in an HttpOnly cookie and a response header for the SPA to read. */
class CsrfTokenExposureFilter : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val deferredToken = request.getAttribute(DeferredCsrfToken::class.java.name) as? DeferredCsrfToken
        deferredToken?.get()?.let { token: CsrfToken ->
            response.setHeader(CSRF_TOKEN_HEADER, token.token)
        }
        filterChain.doFilter(request, response)
    }

    companion object {
        const val CSRF_TOKEN_HEADER = "X-CSRF-TOKEN"
    }
}
