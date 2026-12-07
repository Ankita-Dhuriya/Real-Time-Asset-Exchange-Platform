// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/rules/ProviderPriceRule.kt

package com.assetexchange.pricing.rules

import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class ProviderPriceRule {

    val name = "PROVIDER_PRICE"

    fun apply(
        context: PricingContext,
        currentPrice: BigDecimal
    ): RuleResult {

        val multiplier =
            context.providerMultiplier
                .max(BigDecimal.ZERO)

        return RuleResult(
            price = currentPrice.multiply(
                multiplier
            ),
            applied = multiplier != BigDecimal.ONE
        )
    }
}

data class RuleResult(
    val price: BigDecimal,
    val applied: Boolean
)