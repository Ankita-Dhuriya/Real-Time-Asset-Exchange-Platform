// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/config/DatabaseConfig.kt

package com.assetexchange.asset.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "asset.database")
data class DatabaseConfig(
    var enabled: Boolean = false,
    var url: String = "",
    var username: String = "",
    var password: String = ""
)