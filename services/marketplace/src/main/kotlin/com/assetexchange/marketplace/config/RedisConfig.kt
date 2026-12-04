// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/config/RedisConfig.kt

package com.assetexchange.marketplace.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "marketplace.redis")
class RedisConfig {

    var enabled: Boolean = false

    var host: String = "localhost"

    var port: Int = 6379

    var database: Int = 0

    var ttlSeconds: Long = 60

    var keyPrefix: String = "marketplace:"
}