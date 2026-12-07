package com.assetexchange.pricing.services

import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class DynamicPricingService {

    fun demandMultiplier(
        demandLevel: BigDecimal?
    ): BigDecimal {
        val resolvedDemand = demandLevel ?: DEFAULT_DEMAND_LEVEL

        require(resolvedDemand >= BigDecimal.ZERO) {
            "Demand level cannot be negative"
        }

        /*
         * Missing AI forecast signals (null) safely fall back to 1.0 (normal demand).
         * Demand level is normalized around 1.0 and capped to prevent extreme spikes.
         *
         * 1.0 = normal / fallback demand when AI forecast is unavailable
         * 1.5 = high demand
         * 2.0 = very high demand
         * 5.0 = maximum allowed multiplier cap
         */
        return resolvedDemand
            .coerceAtLeast(MIN_MULTIPLIER)
            .coerceAtMost(MAX_MULTIPLIER)
            .setScale(
                SCALE,
                RoundingMode.HALF_UP
            )
    }

    fun demandMultiplier(
        context: PricingContext
    ): BigDecimal =
        demandMultiplier(context.effectiveDemandLevel())

    fun applyMultiplier(
        price: BigDecimal,
        multiplier: BigDecimal
    ): BigDecimal {
        require(price >= BigDecimal.ZERO) {
            "Price cannot be negative"
        }
        require(multiplier >= BigDecimal.ZERO) {
            "Multiplier cannot be negative"
        }

        return price.multiply(multiplier)
    }

    companion object {
        private const val SCALE = 4
        private val DEFAULT_DEMAND_LEVEL: BigDecimal = BigDecimal.ONE
        private val MIN_MULTIPLIER: BigDecimal = BigDecimal.ONE
        private val MAX_MULTIPLIER: BigDecimal = BigDecimal("5.0000")
    }
}

private fun BigDecimal.coerceAtLeast(
    minimum: BigDecimal
): BigDecimal =
    if (this.compareTo(minimum) < 0) minimum else this

private fun BigDecimal.coerceAtMost(
    maximum: BigDecimal
): BigDecimal =
    if (this.compareTo(maximum) > 0) maximum else this