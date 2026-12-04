// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/events/AllocationCreatedEvent.kt

package com.assetexchange.allocation.events

import com.assetexchange.allocation.models.Allocation
import java.time.Instant
import java.util.UUID

data class AllocationCreatedEvent(
    val eventId: String,
    val allocationId: String,
    val reservationId: String,
    val assetId: String,
    val providerId: String,
    val resourceId: String,
    val quantity: Int,
    val occurredAt: Instant
) {

    companion object {

        fun from(
            allocation: Allocation
        ): AllocationCreatedEvent {

            return AllocationCreatedEvent(
                eventId = UUID.randomUUID().toString(),
                allocationId = allocation.id,
                reservationId = allocation.reservationId,
                assetId = allocation.assetId,
                providerId = allocation.providerId,
                resourceId = allocation.resourceId,
                quantity = allocation.quantity,
                occurredAt = allocation.updatedAt
            )
        }
    }
}