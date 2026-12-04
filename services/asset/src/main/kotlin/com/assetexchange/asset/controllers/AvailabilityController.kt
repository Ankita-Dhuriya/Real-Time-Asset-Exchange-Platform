// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/controllers/AvailabilityController.kt

package com.assetexchange.asset.controllers

import com.assetexchange.asset.models.Availability
import com.assetexchange.asset.services.AvailabilityService
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

data class AvailabilityRequest(
    val start: Instant,
    val end: Instant
)

data class AvailabilityResponse(
    val id: UUID,
    val assetId: UUID,
    val start: Instant,
    val end: Instant
)

data class AvailabilityCheckResponse(
    val assetId: UUID,
    val start: Instant,
    val end: Instant,
    val available: Boolean
)

@RestController
@RequestMapping("/api/assets/{assetId}/availability")
class AvailabilityController(
    private val availabilityService:
        AvailabilityService
) {

    @PostMapping
    fun addAvailability(
        @PathVariable assetId: UUID,
        @RequestBody request:
            AvailabilityRequest
    ): AvailabilityResponse {

        return availabilityService
            .addAvailability(
                assetId = assetId,
                start = request.start,
                end = request.end
            )
            .toResponse()
    }

    @GetMapping
    fun getAvailability(
        @PathVariable assetId: UUID
    ): List<AvailabilityResponse> {

        return availabilityService
            .getAvailability(assetId)
            .map { it.toResponse() }
    }

    @GetMapping("/check")
    fun checkAvailability(
        @PathVariable assetId: UUID,
        @RequestParam start: Instant,
        @RequestParam end: Instant
    ): AvailabilityCheckResponse {

        return AvailabilityCheckResponse(
            assetId = assetId,
            start = start,
            end = end,
            available =
                availabilityService.isAvailable(
                    assetId = assetId,
                    start = start,
                    end = end
                )
        )
    }

    private fun Availability.toResponse():
        AvailabilityResponse {

        return AvailabilityResponse(
            id = id,
            assetId = assetId,
            start = start,
            end = end
        )
    }
}