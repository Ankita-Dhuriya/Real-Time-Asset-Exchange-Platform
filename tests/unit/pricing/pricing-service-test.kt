// Kotlin implementation placeholder: tests/unit/pricing/pricing-service-test.kt
package com.assetexchange.tests.unit.pricing

import com.assetexchange.pricing.models.PricingContext
import com.assetexchange.pricing.services.PricingService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class PricingServiceTest {

    private val service = PricingService()

    @Test
    fun `base price should be returned when no multiplier applies`() {
        val context = PricingContext(
            assetId = "asset-1",
            providerId = "provider-1",
            quantity = 1,
            start = Instant.now(),
            end = Instant.now().plus(1, ChronoUnit.HOURS),
            basePrice = 100.0,
            demandLevel = 1.0,
            providerMultiplier = 1.0
        )

        val result = service.calculate(context)

        assertEquals(100.0, result.finalPrice, 0.01)
    }

    @Test
    fun `demand multiplier should increase price`() {
        val context = PricingContext(
            assetId = "asset-1",
            providerId = "provider-1",
            quantity = 1,
            start = Instant.now(),
            end = Instant.now().plus(1, ChronoUnit.HOURS),
            basePrice = 100.0,
            demandLevel = 2.0,
            providerMultiplier = 1.0
        )

        val result = service.calculate(context)

        assertTrue(result.finalPrice > 100.0)
    }

    @Test
    fun `quantity should scale total price`() {
        val context = PricingContext(
            assetId = "asset-1",
            providerId = "provider-1",
            quantity = 5,
            start = Instant.now(),
            end = Instant.now().plus(1, ChronoUnit.HOURS),
            basePrice = 100.0,
            demandLevel = 1.0,
            providerMultiplier = 1.0
        )

        val result = service.calculate(context)

        assertEquals(500.0, result.finalPrice, 0.01)
    }

    @Test
    fun `invalid base price should be rejected`() {
        val context = PricingContext(
            assetId = "asset-1",
            providerId = "provider-1",
            quantity = 1,
            start = Instant.now(),
            end = Instant.now().plus(1, ChronoUnit.HOURS),
            basePrice = -10.0,
            demandLevel = 1.0,
            providerMultiplier = 1.0
        )

        assertThrows(IllegalArgumentException::class.java) {
            service.calculate(context)
        }
    }
}