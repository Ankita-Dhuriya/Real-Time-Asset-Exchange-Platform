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

    /**
     * Atomically saves [item] only if no newer version or later timestamp
     * is already stored for [item.id]. Returns null when rejected as stale.
     */
    fun saveIfNotStale(
        item: Availability
    ): Availability? {
        var accepted: Availability? = null

        availability.compute(item.id) { _, current ->
            if (current == null) {
                accepted = item
                item
            } else if (item.isStaleComparedTo(current)) {
                accepted = null
                current
            } else if (item.version == current.version && item.updatedAt == current.updatedAt) {
                val bumped = item.copy(version = current.version + 1L)
                accepted = bumped
                bumped
            } else {
                val normalizedVersion = maxOf(item.version, current.version + 1L)
                val updated = item.copy(version = normalizedVersion)
                accepted = updated
                updated
            }
        }

        return accepted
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