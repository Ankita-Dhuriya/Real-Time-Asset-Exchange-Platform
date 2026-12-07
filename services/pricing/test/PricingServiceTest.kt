// Kotlin implementation placeholder: services/pricing/src/test/kotlin/PricingServiceTest.kt

package com.assetexchange.pricing

import com.assetexchange.pricing.models.PricingContext
import com.assetexchange.pricing.rules.BasePriceRule
import com.assetexchange.pricing.rules.DemandMultiplierRule
import com.assetexchange.pricing.rules.ProviderPriceRule
import com.assetexchange.pricing.rules.TimeBasedRule
import com.assetexchange.pricing.services.PricingService
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import kotlin.test.assertEquals

class PricingServiceTest {

    private val service =
        PricingService(
            basePriceRule = BasePriceRule(),
            demandMultiplierRule = DemandMultiplierRule(),
            timeBasedRule = TimeBasedRule(),
            providerPriceRule = ProviderPriceRule()
        )

    @Test
    fun `should calculate base price`() {

        val result =
            service.calculate(
                PricingContext(
                    assetId = "asset-1",
                    providerId = "provider-1",
                    quantity = 1,
                    start = Instant.parse(
                        "2026-01-05T10:00:00Z"
                    ),
                    end = Instant.parse(
                        "2026-01-05T12:00:00Z"
                    ),
                    basePrice = BigDecimal("100")
                )
            )

        assertEquals(
            BigDecimal("100.00"),
            result.finalPrice
        )
    }

    @Test
    fun `should apply demand multiplier`() {

        val result =
            service.calculate(
                PricingContext(
                    assetId = "asset-1",
                    providerId = "provider-1",
                    quantity = 1,
                    start = Instant.parse(
                        "2026-01-05T10:00:00Z"
                    ),
                    end = Instant.parse(
                        "2026-01-05T12:00:00Z"
                    ),
                    basePrice = BigDecimal("100"),
                    demandLevel = BigDecimal("1.5")
                )
            )

        assertEquals(
            BigDecimal("150.00"),
            result.finalPrice
        )
    }

    @Test
    fun `should multiply by quantity`() {

        val result =
            service.calculate(
                PricingContext(
                    assetId = "asset-1",
                    providerId = "provider-1",
                    quantity = 3,
                    start = Instant.parse(
                        "2026-01-05T10:00:00Z"
                    ),
                    end = Instant.parse(
                        "2026-01-05T12:00:00Z"
                    ),
                    basePrice = BigDecimal("100")
                )
            )

        assertEquals(
            BigDecimal("300.00"),
            result.finalPrice
        )
    }

    @Test
    fun `should apply provider multiplier`() {

        val result =
            service.calculate(
                PricingContext(
                    assetId = "asset-1",
                    providerId = "provider-1",
                    quantity = 1,
                    start = Instant.parse(
                        "2026-01-05T10:00:00Z"
                    ),
                    end = Instant.parse(
                        "2026-01-05T12:00:00Z"
                    ),
                    basePrice = BigDecimal("100"),
                    providerMultiplier = BigDecimal("1.2")
                )
            )

        assertEquals(
            BigDecimal("120.00"),
            result.finalPrice
        )
    }
}