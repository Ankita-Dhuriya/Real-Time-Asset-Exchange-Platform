// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/consumers/AssetEventConsumer.kt

package com.assetexchange.marketplace.consumers

import com.assetexchange.marketplace.models.AssetSearchDocument
import com.assetexchange.marketplace.services.SearchService
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class AssetEventConsumer(
    private val searchService: SearchService
) {

    fun onAssetCreated(event: AssetCreatedMessage) {

        val existing = searchService.get(event.assetId)

        /*
         * Idempotency guard.
         *
         * In production this should normally be backed by
         * an event ID / offset store rather than only checking
         * the current document.
         */
        if (existing != null &&
            existing.indexedAt >= event.occurredAt
        ) {
            return
        }

        val document = AssetSearchDocument(
            assetId = event.assetId,
            providerId = event.providerId,
            name = event.name,
            description = event.description,
            assetType = event.assetType,
            status = event.status,
            totalCapacity = event.totalCapacity,
            availableCapacity = event.totalCapacity,
            reservedCapacity = 0,
            availabilityWindows = emptyList(),
            indexedAt = event.occurredAt
        )

        searchService.index(document)
    }

    fun onAssetUpdated(event: AssetUpdatedMessage) {

        val existing = searchService.get(event.assetId)
            ?: return

        if (existing.indexedAt >= event.occurredAt) {
            return
        }

        searchService.index(
            existing.copy(
                name = event.name ?: existing.name,
                description = event.description ?: existing.description,
                assetType = event.assetType ?: existing.assetType,
                status = event.status ?: existing.status,
                indexedAt = event.occurredAt
            )
        )
    }
}

data class AssetCreatedMessage(
    val assetId: String,
    val providerId: String,
    val name: String,
    val description: String?,
    val assetType: String,
    val status: String,
    val totalCapacity: Int,
    val occurredAt: Instant = Instant.now()
)

data class AssetUpdatedMessage(
    val assetId: String,
    val name: String?,
    val description: String?,
    val assetType: String?,
    val status: String?,
    val occurredAt: Instant = Instant.now()
)