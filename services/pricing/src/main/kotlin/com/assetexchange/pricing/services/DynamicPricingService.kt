// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/services/DynamicPricingService.kt

package com.assetexchange.pricing.services

import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class DynamicPricingService {

    fun demandMultiplier(
        demandLevel: BigDecimal
    ): BigDecimal {

        require(demandLevel >= BigDecimal.ZERO) {
            "Demand level cannot be negative"
        }

        /*
         * Demand level is normalized around 1.0.
         *
         * 1.0 = normal demand
         * 1.5 = high demand
         * 2.0 = very high demand
         */
        return demandLevel
            .coerceAtLeast(BigDecimal.ONE)
            .setScale(
                4,
                java.math.RoundingMode.HALF_UP
            )
    }

    fun applyMultiplier(
        price: BigDecimal,
        multiplier: BigDecimal
    ): BigDecimal {

        require(price >= BigDecimal.ZERO)
        require(multiplier >= BigDecimal.ZERO)

        return price.multiply(multiplier)
    }
}

private fun BigDecimal.coerceAtLeast(
    minimum: BigDecimal
): BigDecimal {
    return if (this < minimum) minimum else this
}