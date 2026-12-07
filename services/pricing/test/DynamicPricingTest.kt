package com.assetexchange.pricing

import com.assetexchange.pricing.models.PricingContext
import com.assetexchange.pricing.services.DynamicPricingService
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DynamicPricingTest {

    private val service =
        DynamicPricingService()

    @Test
    fun `missing demand signal should safely fall back to multiplier one`() {
        val multiplier =
            service.demandMultiplier(null)

        assertEquals(
            BigDecimal("1.0000"),
            multiplier
        )
    }

    @Test
    fun `pricing context without forecast signal falls back cleanly`() {
        val start = Instant.parse("2026-12-07T10:00:00Z")
        val end = Instant.parse("2026-12-07T12:00:00Z")

        val context = PricingContext(
            assetId = "asset-gpu-01",
            providerId = "provider-01",
            quantity = 2,
            start = start,
            end = end,
            basePrice = BigDecimal("100.00"),
            demandLevel = null
        )

        assertFalse(context.hasDemandSignal())
        assertEquals(BigDecimal.ONE, context.effectiveDemandLevel())
        assertEquals(BigDecimal("1.0000"), service.demandMultiplier(context))
    }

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