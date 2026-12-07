// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/rules/DemandMultiplierRule.kt
package com.assetexchange.pricing.rules

import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class DemandMultiplierRule {

    val name = "DEMAND_MULTIPLIER"

    fun apply(
        context: PricingContext,
        currentPrice: BigDecimal
    ): RuleResult {

        val multiplier =
            context.demandLevel
                .max(BigDecimal.ONE)

        val changed =
            multiplier != BigDecimal.ONE

        return RuleResult(
            price = currentPrice.multiply(
                multiplier
            ),
            applied = changed
        )
    }
}