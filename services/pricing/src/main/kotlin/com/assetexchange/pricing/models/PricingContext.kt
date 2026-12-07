// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/models/PricingContext.kt

package com.assetexchange.pricing.models

import java.math.BigDecimal
import java.time.Instant

data class PricingContext(
    val assetId: String,
    val providerId: String,
    val quantity: Int,
    val start: Instant,
    val end: Instant,
    val basePrice: BigDecimal,
    val demandLevel: BigDecimal = BigDecimal.ONE,
    val providerMultiplier: BigDecimal = BigDecimal.ONE
) {

    init {
        require(assetId.isNotBlank())
        require(providerId.isNotBlank())
        require(quantity > 0)
        require(end.isAfter(start))
        require(basePrice >= BigDecimal.ZERO)
        require(demandLevel >= BigDecimal.ZERO)
        require(providerMultiplier >= BigDecimal.ZERO)
    }
}