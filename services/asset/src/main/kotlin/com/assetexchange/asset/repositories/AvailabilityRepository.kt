// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/repositories/AvailabilityRepository.kt

package com.assetexchange.asset.repositories

import com.assetexchange.asset.models.Availability
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class AvailabilityRepository {

    private val availability =
        ConcurrentHashMap<UUID, Availability>()

    fun save(
        item: Availability
    ): Availability {
        availability[item.id] = item
        return item
    }

    fun findById(
        id: UUID
    ): Availability? {
        return availability[id]
    }

    fun findByAssetId(
        assetId: UUID
    ): List<Availability> {
        return availability.values
            .filter {
                it.assetId == assetId
            }
            .sortedBy {
                it.start
            }
    }

    fun findOverlapping(
        assetId: UUID,
        start: Instant,
        end: Instant
    ): List<Availability> {
        return availability.values
            .filter {
                it.assetId == assetId &&
                    it.overlaps(start, end)
            }
            .sortedBy {
                it.start
            }
    }

    fun deleteAll() {
        availability.clear()
    }
}