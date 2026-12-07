// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/controllers/PricingController.kt

package com.assetexchange.pricing.controllers

import com.assetexchange.pricing.models.PriceQuote
import com.assetexchange.pricing.models.PricingContext
import com.assetexchange.pricing.services.PriceQuoteService
import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.Instant

@RestController
@RequestMapping("/api/pricing")
class PricingController(
    private val priceQuoteService: PriceQuoteService
) {

    @PostMapping("/quotes")
    @ResponseStatus(HttpStatus.CREATED)
    fun createQuote(
        @Valid
        @RequestBody
        request: CreateQuoteRequest
    ): PriceQuote {

        return priceQuoteService.createQuote(
            PricingContext(
                assetId = request.assetId,
                providerId = request.providerId,
                quantity = request.quantity,
                start = request.start,
                end = request.end,
                basePrice = request.basePrice,
                demandLevel = request.demandLevel,
                providerMultiplier = request.providerMultiplier
            )
        )
    }

    data class CreateQuoteRequest(

        @field:NotBlank
        val assetId: String,

        @field:NotBlank
        val providerId: String,

        @field:Min(1)
        val quantity: Int,

        val start: Instant,

        val end: Instant,

        @field:DecimalMin("0.0")
        val basePrice: BigDecimal,

        @field:DecimalMin("0.0")
        val demandLevel: BigDecimal = BigDecimal.ONE,

        @field:DecimalMin("0.0")
        val providerMultiplier: BigDecimal = BigDecimal.ONE
    )
}