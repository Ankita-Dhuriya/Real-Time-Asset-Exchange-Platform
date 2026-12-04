// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/consumers/CapacityEventConsumer.kt

package com.assetexchange.marketplace.consumers

import com.assetexchange.marketplace.services.SearchService
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class CapacityEventConsumer(
    private val searchService: SearchService
) {

    fun onCapacityUpdated(event: CapacityUpdatedMessage) {

        val existing = searchService.get(event.assetId)
            ?: return

        if (existing.indexedAt >= event.occurredAt) {
            return
        }

        searchService.index(
            existing.copy(
                totalCapacity = event.totalCapacity,
                availableCapacity = event.availableCapacity,
                reservedCapacity = event.reservedCapacity,
                indexedAt = event.occurredAt
            )
        )
    }
}

data class CapacityUpdatedMessage(
    val assetId: String,
    val totalCapacity: Int,
    val availableCapacity: Int,
    val reservedCapacity: Int,
    val occurredAt: Instant = Instant.now()
)