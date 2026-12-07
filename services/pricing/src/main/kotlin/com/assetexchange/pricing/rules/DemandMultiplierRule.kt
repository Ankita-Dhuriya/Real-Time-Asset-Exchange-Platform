package com.assetexchange.pricing.rules

import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode

@Component
class DemandMultiplierRule {

    val name = "DEMAND_MULTIPLIER"

    fun apply(
        context: PricingContext,
        currentPrice: BigDecimal
    ): RuleResult {
        require(currentPrice >= BigDecimal.ZERO) {
            "Current price cannot be negative"
        }

        val rawDemand: BigDecimal? = context.demandLevel
        val normalizedDemand = rawDemand ?: DEFAULT_DEMAND_LEVEL

        require(normalizedDemand > BigDecimal.ZERO) {
            "Demand multiplier must be greater than zero"
        }

        val multiplier = normalizedDemand
            .coerceAtLeast(MIN_MULTIPLIER)
            .coerceAtMost(MAX_MULTIPLIER)
            .setScale(SCALE, RoundingMode.HALF_UP)

        require(multiplier > BigDecimal.ZERO) {
            "Multiplier must be greater than zero"
        }

        val adjustedPrice = currentPrice
            .multiply(multiplier)
            .setScale(2, RoundingMode.HALF_UP)

        val changed = multiplier.compareTo(BigDecimal.ONE) != 0

        return RuleResult(
            price = adjustedPrice,
            applied = changed
        )
    }

    private fun BigDecimal.coerceAtLeast(minimum: BigDecimal): BigDecimal =
        if (this.compareTo(minimum) < 0) minimum else this

    private fun BigDecimal.coerceAtMost(maximum: BigDecimal): BigDecimal =
        if (this.compareTo(maximum) > 0) maximum else this

    companion object {
        private const val SCALE = 4
        private val DEFAULT_DEMAND_LEVEL: BigDecimal = BigDecimal.ONE
        private val MIN_MULTIPLIER: BigDecimal = BigDecimal.ONE
        private val MAX_MULTIPLIER: BigDecimal = BigDecimal("5.0000")
    }
}