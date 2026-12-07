// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/rules/TimeBasedRule.kt
package com.assetexchange.pricing.rules

import com.assetexchange.pricing.models.PricingContext
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.DayOfWeek

@Component
class TimeBasedRule {

    val name = "TIME_BASED"

    fun apply(
        context: PricingContext,
        currentPrice: BigDecimal
    ): RuleResult {

        val day =
            context.start
                .atZone(java.time.ZoneOffset.UTC)
                .dayOfWeek

        /*
         * Weekend multiplier.
         *
         * This is intentionally simple and deterministic.
         * A production implementation can load configurable
         * pricing calendars.
         */
        val multiplier =
            when (day) {
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY ->
                    BigDecimal("1.10")

                else ->
                    BigDecimal.ONE
            }

        return RuleResult(
            price = currentPrice.multiply(
                multiplier
            ),
            applied = multiplier != BigDecimal.ONE
        )
    }
}