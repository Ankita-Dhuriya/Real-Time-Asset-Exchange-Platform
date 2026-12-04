// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/services/AllocationService.kt
package com.assetexchange.allocation.services

import com.assetexchange.allocation.events.AllocationCompletedEvent
import com.assetexchange.allocation.events.AllocationCreatedEvent
import com.assetexchange.allocation.models.Allocation
import com.assetexchange.allocation.models.AllocationStatus
import com.assetexchange.allocation.providers.ProviderAdapter
import com.assetexchange.allocation.repositories.AllocationRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class AllocationService(
    private val repository: AllocationRepository,
    private val resourceMatcher: ResourceMatcher,
    private val providerAdapter: ProviderAdapter,
    private val clock: Clock = Clock.systemUTC()
) {

    fun allocate(
        reservationId: String,
        assetId: String,
        providerId: String,
        quantity: Int
    ): Allocation {

        require(reservationId.isNotBlank())
        require(assetId.isNotBlank())
        require(providerId.isNotBlank())
        require(quantity > 0)

        repository.findByReservationId(reservationId)?.let {
            return it
        }

        val resource = resourceMatcher.match(
            assetId = assetId,
            providerId = providerId,
            quantity = quantity
        )

        val now = Instant.now(clock)

        val pending = Allocation(
            id = UUID.randomUUID().toString(),
            reservationId = reservationId,
            assetId = assetId,
            providerId = providerId,
            resourceId = resource.resourceId,
            quantity = quantity,
            status = AllocationStatus.PENDING,
            createdAt = now,
            updatedAt = now,
            providerReference = null,
            failureReason = null
        )

        repository.save(pending)

        return try {

            val providerResult =
                providerAdapter.allocate(
                    providerId = providerId,
                    resourceId = resource.resourceId,
                    quantity = quantity
                )

            val allocated = pending.copy(
                status = AllocationStatus.ALLOCATED,
                providerReference = providerResult.providerReference,
                updatedAt = Instant.now(clock)
            )

            repository.save(allocated)

            AllocationCreatedEvent.from(allocated)

            allocated

        } catch (exception: Exception) {

            val failed = pending.copy(
                status = AllocationStatus.FAILED,
                failureReason = exception.message
                    ?: "Provider allocation failed",
                updatedAt = Instant.now(clock)
            )

            repository.save(failed)

            failed
        }
    }

    fun getAllocation(
        allocationId: String
    ): Allocation {
        return repository.findById(allocationId)
            ?: throw NoSuchElementException(
                "Allocation not found: $allocationId"
            )
    }

    fun complete(
        allocationId: String
    ): Allocation {

        val allocation = getAllocation(allocationId)

        require(
            allocation.status == AllocationStatus.ALLOCATED
        ) {
            "Only allocated resources can be completed"
        }

        val completed = allocation.copy(
            status = AllocationStatus.COMPLETED,
            updatedAt = Instant.now(clock)
        )

        repository.save(completed)

        AllocationCompletedEvent.from(completed)

        return completed
    }
}