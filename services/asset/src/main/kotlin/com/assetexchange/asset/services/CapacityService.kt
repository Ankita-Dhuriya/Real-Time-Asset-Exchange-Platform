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

        validateBoundaries(
            total = total,
            available = total,
            reserved = 0L
        )

        val capacity = Capacity(
            assetId = assetId,
            total = total,
            available = total,
            reserved = 0L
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

        validateBoundaries(
            total = total,
            available = available,
            reserved = reserved
        )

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

        require(amount <= Long.MAX_VALUE - current.reserved) {
            "reserved capacity overflow"
        }

        val nextAvailable = current.available - amount
        val nextReserved = current.reserved + amount

        validateBoundaries(
            total = current.total,
            available = nextAvailable,
            reserved = nextReserved
        )

        return updateCapacity(
            assetId = assetId,
            total = current.total,
            available = nextAvailable,
            reserved = nextReserved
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

        require(amount <= Long.MAX_VALUE - current.available) {
            "available capacity overflow"
        }

        val nextAvailable = current.available + amount
        val nextReserved = current.reserved - amount

        validateBoundaries(
            total = current.total,
            available = nextAvailable,
            reserved = nextReserved
        )

        return updateCapacity(
            assetId = assetId,
            total = current.total,
            available = nextAvailable,
            reserved = nextReserved
        )
    }

    fun createEvent(
        assetId: UUID
    ): CapacityUpdatedEvent {
        return CapacityUpdatedEvent.from(
            getCapacity(assetId)
        )
    }

    private fun validateBoundaries(
        total: Long,
        available: Long,
        reserved: Long
    ) {
        require(total >= 0) {
            "capacity cannot be negative"
        }
        require(available >= 0) {
            "available capacity cannot be negative"
        }
        require(reserved >= 0) {
            "reserved capacity cannot be negative"
        }
        require(reserved <= total) {
            "reserved capacity cannot exceed total capacity"
        }
        require(available <= Long.MAX_VALUE - reserved) {
            "available and reserved capacity overflow"
        }
        require(available + reserved <= total) {
            "available + reserved cannot exceed total capacity"
        }
    }
}