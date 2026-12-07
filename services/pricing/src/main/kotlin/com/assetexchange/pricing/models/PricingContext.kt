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
    val demandLevel: BigDecimal? = null,
    val providerMultiplier: BigDecimal = BigDecimal.ONE
) {

    init {
        require(assetId.isNotBlank()) { "assetId cannot be blank" }
        require(providerId.isNotBlank()) { "providerId cannot be blank" }
        require(quantity > 0) { "quantity must be greater than zero" }
        require(end.isAfter(start)) { "end must be after start" }
        require(basePrice >= BigDecimal.ZERO) { "basePrice cannot be negative" }
        demandLevel?.let { demand ->
            require(demand >= BigDecimal.ZERO) { "demandLevel cannot be negative" }
        }
        require(providerMultiplier >= BigDecimal.ZERO) { "providerMultiplier cannot be negative" }
    }

    /**
     * Returns the AI demand signal when available, or falls back to neutral demand (1.0)
     * when the forecasting service signal is missing or unavailable.
     */
    fun effectiveDemandLevel(): BigDecimal =
        demandLevel ?: DEFAULT_DEMAND_LEVEL

    fun hasDemandSignal(): Boolean =
        demandLevel != null

    companion object {
        val DEFAULT_DEMAND_LEVEL: BigDecimal = BigDecimal.ONE
    }
}