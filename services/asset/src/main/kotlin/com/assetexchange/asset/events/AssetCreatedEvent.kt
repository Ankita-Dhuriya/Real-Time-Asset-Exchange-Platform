// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/events/AssetCreatedEvent.kt

package com.assetexchange.asset.events

import com.assetexchange.asset.models.Asset
import java.time.Instant
import java.util.UUID

data class AssetCreatedEvent(
    val eventId: UUID = UUID.randomUUID(),
    val assetId: UUID,
    val providerId: String,
    val assetType: String,
    val occurredAt: Instant = Instant.now()
) {

    companion object {
        fun from(
            asset: Asset
        ): AssetCreatedEvent {
            return AssetCreatedEvent(
                assetId = asset.id,
                providerId = asset.providerId,
                assetType = asset.type.name
            )
        }
    }
}