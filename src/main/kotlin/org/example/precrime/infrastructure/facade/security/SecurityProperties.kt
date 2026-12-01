package org.example.precrime.infrastructure.facade.security

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("precrime.security")
data class SecurityProperties(
    val username: String,
    val password: String,
)
