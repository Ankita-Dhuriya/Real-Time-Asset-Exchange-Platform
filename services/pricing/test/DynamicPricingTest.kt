// Kotlin implementation placeholder: services/pricing/src/test/kotlin/DynamicPricingTest.kt

package com.assetexchange.pricing

import com.assetexchange.pricing.services.DynamicPricingService
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

class DynamicPricingTest {

    private val service =
        DynamicPricingService()

    @Test
    fun `normal demand should use multiplier one`() {

        val multiplier =
            service.demandMultiplier(
                BigDecimal("1.0")
            )

        assertEquals(
            BigDecimal("1.0000"),
            multiplier
        )
    }

    @Test
    fun `high demand should increase multiplier`() {

        val multiplier =
            service.demandMultiplier(
                BigDecimal("1.5")
            )

        assertEquals(
            BigDecimal("1.5000"),
            multiplier
        )
    }

    @Test
    fun `demand below normal should not reduce price`() {

        val multiplier =
            service.demandMultiplier(
                BigDecimal("0.5")
            )

        assertEquals(
            BigDecimal("1.0000"),
            multiplier
        )
    }

    @Test
    fun `should apply multiplier`() {

        val result =
            service.applyMultiplier(
                price = BigDecimal("100"),
                multiplier = BigDecimal("1.5")
            )

        assertEquals(
            BigDecimal("150.0"),
            result
        )
    }
}