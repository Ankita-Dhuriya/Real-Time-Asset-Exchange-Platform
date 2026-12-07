// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/config/PricingConfig.kt
package com.assetexchange.pricing.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
@ConfigurationProperties(prefix = "pricing")
class PricingConfig {

    var currency: String = "USD"

    var quoteTtl: Duration =
        Duration.ofMinutes(5)

    var dynamicPricingEnabled: Boolean = true
}