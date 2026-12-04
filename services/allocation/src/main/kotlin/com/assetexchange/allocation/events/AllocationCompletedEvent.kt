// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/events/AllocationCompletedEvent.kt
package com.assetexchange.allocation.events

import com.assetexchange.allocation.models.Allocation
import java.time.Instant
import java.util.UUID

data class AllocationCompletedEvent(
    val eventId: String,
    val allocationId: String,
    val reservationId: String,
    val assetId: String,
    val providerId: String,
    val occurredAt: Instant
) {

    companion object {

        fun from(
            allocation: Allocation
        ): AllocationCompletedEvent {

            return AllocationCompletedEvent(
                eventId = UUID.randomUUID().toString(),
                allocationId = allocation.id,
                reservationId = allocation.reservationId,
                assetId = allocation.assetId,
                providerId = allocation.providerId,
                occurredAt = allocation.updatedAt
            )
        }
    }
}