// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/services/AvailabilityService.kt

package com.assetexchange.asset.services

import com.assetexchange.asset.models.Availability
import com.assetexchange.asset.repositories.AvailabilityRepository
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class AvailabilityService(
    private val availabilityRepository:
        AvailabilityRepository,
    private val assetService: AssetService
) {

    fun addAvailability(
        assetId: UUID,
        start: Instant,
        end: Instant
    ): Availability {

        assetService.getAsset(assetId)

        require(end.isAfter(start)) {
            "end must be after start"
        }

        val overlaps =
            availabilityRepository.findOverlapping(
                assetId = assetId,
                start = start,
                end = end
            )

        require(overlaps.isEmpty()) {
            "availability window overlaps an existing window"
        }

        val item = Availability(
            assetId = assetId,
            start = start,
            end = end
        )

        return availabilityRepository.save(item)
    }

    fun getAvailability(
        assetId: UUID
    ): List<Availability> {

        assetService.getAsset(assetId)

        return availabilityRepository
            .findByAssetId(assetId)
    }

    fun isAvailable(
        assetId: UUID,
        start: Instant,
        end: Instant
    ): Boolean {

        assetService.getAsset(assetId)

        require(end.isAfter(start)) {
            "end must be after start"
        }

        return availabilityRepository
            .findOverlapping(
                assetId = assetId,
                start = start,
                end = end
            )
            .isNotEmpty()
    }

    fun findMatchingWindows(
        assetId: UUID,
        start: Instant,
        end: Instant
    ): List<Availability> {

        assetService.getAsset(assetId)

        return availabilityRepository
            .findOverlapping(
                assetId = assetId,
                start = start,
                end = end
            )
    }
}