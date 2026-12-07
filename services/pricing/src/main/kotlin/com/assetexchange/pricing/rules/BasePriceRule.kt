// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/rules/BasePriceRule.kt

package com.assetexchange.pricing.rules

import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class BasePriceRule {

    val name = "BASE_PRICE"

    fun apply(
        context: PricingContext,
        currentPrice: BigDecimal
    ): BigDecimal {

        require(context.basePrice >= BigDecimal.ZERO)

        return currentPrice
    }
}