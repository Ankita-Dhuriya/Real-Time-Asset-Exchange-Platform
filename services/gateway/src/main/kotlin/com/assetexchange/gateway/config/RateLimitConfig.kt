// Kotlin implementation placeholder: services/gateway/src/main/kotlin/com/assetexchange/gateway/config/RateLimitConfig.kt
package com.assetexchange.gateway.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "gateway.rate-limit")
data class RateLimitConfig(
    var requestsPerWindow: Long = 100,
    var windowSeconds: Long = 60
)