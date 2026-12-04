// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/services/CapacityService.kt

package com.assetexchange.asset.services

import com.assetexchange.asset.events.CapacityUpdatedEvent
import com.assetexchange.asset.models.Capacity
import com.assetexchange.asset.repositories.CapacityRepository
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class CapacityService(
    private val capacityRepository: CapacityRepository,
    private val assetService: AssetService
) {

    fun getCapacity(
        assetId: UUID
    ): Capacity {

        assetService.getAsset(assetId)

        return capacityRepository.findByAssetId(
            assetId
        ) ?: throw NoSuchElementException(
            "Capacity not found for asset: $assetId"
        )
    }

    fun initializeCapacity(
        assetId: UUID,
        total: Long
    ): Capacity {

        assetService.getAsset(assetId)

        require(total >= 0) {
            "total capacity cannot be negative"
        }

        val capacity = Capacity(
            assetId = assetId,
            total = total,
            available = total,
            reserved = 0
        )

        return capacityRepository.save(capacity)
    }

    fun updateCapacity(
        assetId: UUID,
        total: Long,
        available: Long,
        reserved: Long
    ): Capacity {

        assetService.getAsset(assetId)

        val capacity = Capacity(
            assetId = assetId,
            total = total,
            available = available,
            reserved = reserved,
            updatedAt = Instant.now()
        )

        return capacityRepository.save(capacity)
    }

    fun reserve(
        assetId: UUID,
        amount: Long
    ): Capacity {

        require(amount > 0) {
            "reservation amount must be greater than zero"
        }

        val current = getCapacity(assetId)

        require(current.available >= amount) {
            "insufficient available capacity"
        }

        return updateCapacity(
            assetId = assetId,
            total = current.total,
            available = current.available - amount,
            reserved = current.reserved + amount
        )
    }

    fun release(
        assetId: UUID,
        amount: Long
    ): Capacity {

        require(amount > 0) {
            "release amount must be greater than zero"
        }

        val current = getCapacity(assetId)

        require(current.reserved >= amount) {
            "cannot release more than reserved capacity"
        }

        return updateCapacity(
            assetId = assetId,
            total = current.total,
            available = current.available + amount,
            reserved = current.reserved - amount
        )
    }

    fun createEvent(
        assetId: UUID
    ): CapacityUpdatedEvent {
        return CapacityUpdatedEvent.from(
            getCapacity(assetId)
        )
    }
}