package org.example.precrime.infrastructure.facade.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.HeadersDsl
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.access.HttpStatusAccessDeniedHandler
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfFilter
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler
import org.springframework.security.web.csrf.CsrfTokenRequestHandler
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler
import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter.HeaderValue
import org.springframework.util.StringUtils
import java.util.function.Supplier

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(SecurityProperties::class)
class SecurityConfiguration {
    companion object {
        const val USER_ROLE = "USER"
        private const val LOGIN_URL = "/api/login"
        private const val LOGOUT_URL = "/api/logout"
        private const val HSTS_MAX_AGE_SECONDS = 31536000L // 1 year in seconds
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf {
                csrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse()
                csrfTokenRequestHandler = SpaCsrfTokenRequestHandler()
                sessionAuthenticationStrategy = NullAuthenticatedSessionStrategy()
            }
            addFilterAfter<CsrfFilter>(CsrfCookieFilter())
            headers {
                configureSecurityHeaders()
            }
            authorizeHttpRequests {
                authorize(LOGIN_URL, permitAll)
                authorize("/api/**", authenticated)
                authorize(anyRequest, permitAll)
            }
            formLogin {
                loginProcessingUrl = LOGIN_URL
                permitAll()
                authenticationSuccessHandler = { _, response, _ -> response.status = HttpStatus.OK.value() }
                authenticationFailureHandler = { _, response, _ -> response.status = HttpStatus.UNAUTHORIZED.value() }
            }
            logout {
                logoutUrl = LOGOUT_URL
                logoutSuccessHandler = HttpStatusReturningLogoutSuccessHandler()
            }
            sessionManagement {
                sessionAuthenticationStrategy = NullAuthenticatedSessionStrategy()
                sessionFixation {
                    // Rotate the session id on login without losing the attributes created for the anonymous session.
                    changeSessionId()
                }
            }
            exceptionHandling {
                authenticationEntryPoint = HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                accessDeniedHandler = HttpStatusAccessDeniedHandler(HttpStatus.FORBIDDEN)
            }
        }

        return http.build()
    }

    private fun HeadersDsl.configureSecurityHeaders() {
        frameOptions {
            deny = true
        }
        contentTypeOptions { }
        xssProtection {
            headerValue = HeaderValue.DISABLED
        }
        referrerPolicy {
            policy =
                org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy
                    .STRICT_ORIGIN_WHEN_CROSS_ORIGIN
        }
        httpStrictTransportSecurity {
            includeSubDomains = true
            maxAgeInSeconds = HSTS_MAX_AGE_SECONDS
            preload = true
        }
        contentSecurityPolicy {
            policyDirectives =
                "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; " +
                "img-src 'self' data:; font-src 'self'; connect-src 'self'; frame-ancestors 'none'; form-action 'self'"
        }
        permissionsPolicy {
            policy =
                "accelerometer=(), camera=(), geolocation=(), gyroscope=(), magnetometer=(), " +
                "microphone=(), payment=(), usb=()"
        }
        crossOriginOpenerPolicy {
            policy =
                org.springframework.security.web.header.writers.CrossOriginOpenerPolicyHeaderWriter.CrossOriginOpenerPolicy
                    .SAME_ORIGIN
        }
        crossOriginResourcePolicy {
            policy =
                org.springframework.security.web.header.writers.CrossOriginResourcePolicyHeaderWriter.CrossOriginResourcePolicy
                    .SAME_ORIGIN
        }
    }

    @Bean
    fun userDetailsService(
        properties: SecurityProperties,
        passwordEncoder: PasswordEncoder,
    ): UserDetailsService {
        val user =
            User
                .withUsername(properties.username)
                .password(passwordEncoder.encode(properties.password))
                .roles(USER_ROLE)
                .build()
        return InMemoryUserDetailsManager(user)
    }
}

class SpaCsrfTokenRequestHandler : CsrfTokenRequestHandler {
    private val plain = CsrfTokenRequestAttributeHandler()
    private val xor = XorCsrfTokenRequestAttributeHandler()

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        csrfToken: Supplier<CsrfToken>,
    ) {
        xor.handle(request, response, csrfToken)
    }

    override fun resolveCsrfTokenValue(
        request: HttpServletRequest,
        csrfToken: CsrfToken,
    ): String? {
        val headerValue = request.getHeader(csrfToken.headerName)
        return if (StringUtils.hasText(headerValue)) {
            plain.resolveCsrfTokenValue(request, csrfToken)
        } else {
            xor.resolveCsrfTokenValue(request, csrfToken)
        }
    }
}
