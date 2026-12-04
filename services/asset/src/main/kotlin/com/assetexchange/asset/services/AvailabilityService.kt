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
        end: Instant,
        updatedAt: Instant = Instant.now()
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
            end = end,
            version = 1L,
            updatedAt = updatedAt
        )

        return availabilityRepository.save(item)
    }

    fun updateAvailability(
        availabilityId: UUID,
        start: Instant,
        end: Instant,
        expectedVersion: Long,
        updateTimestamp: Instant
    ): Availability {

        require(end.isAfter(start)) {
            "end must be after start"
        }
        require(expectedVersion >= 1L) {
            "expectedVersion must be >= 1"
        }

        val existing = availabilityRepository.findById(availabilityId)
            ?: throw NoSuchElementException("Availability not found: $availabilityId")

        assetService.getAsset(existing.assetId)

        if (expectedVersion < existing.version || updateTimestamp.isBefore(existing.updatedAt)) {
            throw IllegalStateException(
                "Stale availability update rejected for $availabilityId: incoming version=$expectedVersion (current=${existing.version}), incoming timestamp=$updateTimestamp (current=${existing.updatedAt})"
            )
        }

        val overlaps = availabilityRepository.findOverlapping(
            assetId = existing.assetId,
            start = start,
            end = end
        ).filter { it.id != availabilityId }

        require(overlaps.isEmpty()) {
            "availability window overlaps an existing window"
        }

        val candidate = existing.copy(
            start = start,
            end = end,
            version = existing.version + 1L,
            updatedAt = updateTimestamp
        )

        return availabilityRepository.saveIfNotStale(candidate)
            ?: throw IllegalStateException(
                "Stale availability update rejected concurrently for $availabilityId"
            )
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