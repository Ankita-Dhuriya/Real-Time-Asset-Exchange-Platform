// Kotlin implementation placeholder: services/gateway/src/main/kotlin/com/assetexchange/gateway/config/GatewayConfig.kt
package com.assetexchange.gateway.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "gateway")
data class GatewayConfig(
    var port: Int = 8080,
    var authToken: String = "dev-token",
    var assetServiceUrl: String = "http://localhost:8081",
    var requestServiceUrl: String = "http://localhost:8082",
    var eventServiceUrl: String = "http://localhost:8083"
)