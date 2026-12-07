// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/services/PricingService.kt

package com.assetexchange.pricing.services

import com.assetexchange.pricing.models.PricingContext
import com.assetexchange.pricing.rules.BasePriceRule
import com.assetexchange.pricing.rules.DemandMultiplierRule
import com.assetexchange.pricing.rules.PriceRuleEngine
import com.assetexchange.pricing.rules.ProviderPriceRule
import com.assetexchange.pricing.rules.TimeBasedRule
import org.springframework.stereotype.Service
import java.math.BigDecimal

@Service
class PricingService(
    private val basePriceRule: BasePriceRule,
    private val demandMultiplierRule: DemandMultiplierRule,
    private val timeBasedRule: TimeBasedRule,
    private val providerPriceRule: ProviderPriceRule
) {

    fun calculate(
        context: PricingContext
    ): PricingResult {

        require(context.end.isAfter(context.start)) {
            "Pricing end must be after start"
        }

        var price =
            basePriceRule.apply(
                context,
                context.basePrice
            )

        val appliedRules =
            mutableListOf<String>()

        appliedRules.add(
            basePriceRule.name
        )

        val demandResult =
            demandMultiplierRule.apply(
                context,
                price
            )

        price = demandResult.price

        if (demandResult.applied) {
            appliedRules.add(
                demandMultiplierRule.name
            )
        }

        val timeResult =
            timeBasedRule.apply(
                context,
                price
            )

        price = timeResult.price

        if (timeResult.applied) {
            appliedRules.add(
                timeBasedRule.name
            )
        }

        val providerResult =
            providerPriceRule.apply(
                context,
                price
            )

        price = providerResult.price

        if (providerResult.applied) {
            appliedRules.add(
                providerPriceRule.name
            )
        }

        price = price
            .multiply(
                BigDecimal(context.quantity)
            )
            .setScale(
                2,
                java.math.RoundingMode.HALF_UP
            )

        return PricingResult(
            basePrice = context.basePrice,
            finalPrice = price,
            appliedRules = appliedRules
        )
    }
}

data class PricingResult(
    val basePrice: BigDecimal,
    val finalPrice: BigDecimal,
    val appliedRules: List<String>
)