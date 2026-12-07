// Kotlin implementation placeholder: services/notification/src/main/kotlin/com/assetexchange/notification/config/NotificationConfig.kt
package com.assetexchange.notification.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "notification")
class NotificationConfig {

    var emailEnabled: Boolean = true

    var pushEnabled: Boolean = true
}