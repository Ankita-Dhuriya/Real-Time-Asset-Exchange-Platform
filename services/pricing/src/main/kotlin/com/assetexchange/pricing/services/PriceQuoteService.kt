// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/services/PriceQuoteService.kt

package com.assetexchange.pricing.services

import com.assetexchange.pricing.config.PricingConfig
import com.assetexchange.pricing.models.PriceQuote
import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class PriceQuoteService(
    private val pricingService: PricingService,
    private val config: PricingConfig,
    private val clock: Clock = Clock.systemUTC()
) {

    fun createQuote(
        context: PricingContext
    ): PriceQuote {

        val result =
            pricingService.calculate(context)

        val now =
            Instant.now(clock)

        return PriceQuote(
            id = UUID.randomUUID().toString(),
            assetId = context.assetId,
            providerId = context.providerId,
            quantity = context.quantity,
            currency = config.currency,
            basePrice = result.basePrice,
            finalPrice = result.finalPrice,
            appliedRules = result.appliedRules,
            createdAt = now,
            expiresAt = now.plus(
                config.quoteTtl
            )
        )
    }

    fun isExpired(
        quote: PriceQuote
    ): Boolean {
        return !Instant.now(clock)
            .isBefore(quote.expiresAt)
    }
}