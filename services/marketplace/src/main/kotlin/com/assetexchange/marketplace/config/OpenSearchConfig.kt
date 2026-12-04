// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/config/OpenSearchConfig.kt

package com.assetexchange.marketplace.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "marketplace.opensearch")
class OpenSearchConfig {

    var enabled: Boolean = false

    var endpoint: String = "http://localhost:9200"

    var indexName: String = "asset-search"

    var username: String = ""

    var password: String = ""

    var connectionTimeoutMs: Long = 2000

    var readTimeoutMs: Long = 5000
}