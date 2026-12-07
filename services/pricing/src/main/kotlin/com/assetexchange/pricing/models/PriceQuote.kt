// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/models/PriceQuote.kt

package com.assetexchange.pricing.models

import java.math.BigDecimal
import java.time.Instant

data class PriceQuote(
    val id: String,
    val assetId: String,
    val providerId: String,
    val quantity: Int,
    val currency: String,
    val basePrice: BigDecimal,
    val finalPrice: BigDecimal,
    val appliedRules: List<String>,
    val createdAt: Instant,
    val expiresAt: Instant
) {

    init {
        require(id.isNotBlank())
        require(assetId.isNotBlank())
        require(providerId.isNotBlank())
        require(quantity > 0)
        require(currency.isNotBlank())
        require(basePrice >= BigDecimal.ZERO)
        require(finalPrice >= BigDecimal.ZERO)
        require(!expiresAt.isBefore(createdAt))
    }
}