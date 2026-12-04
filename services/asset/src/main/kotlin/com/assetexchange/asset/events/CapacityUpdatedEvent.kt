// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/events/CapacityUpdatedEvent.kt

package com.assetexchange.asset.events

import com.assetexchange.asset.models.Capacity
import java.time.Instant
import java.util.UUID

data class CapacityUpdatedEvent(
    val eventId: UUID = UUID.randomUUID(),
    val assetId: UUID,
    val total: Long,
    val available: Long,
    val reserved: Long,
    val occurredAt: Instant = Instant.now()
) {

    companion object {
        fun from(
            capacity: Capacity
        ): CapacityUpdatedEvent {
            return CapacityUpdatedEvent(
                assetId = capacity.assetId,
                total = capacity.total,
                available = capacity.available,
                reserved = capacity.reserved
            )
        }
    }
}