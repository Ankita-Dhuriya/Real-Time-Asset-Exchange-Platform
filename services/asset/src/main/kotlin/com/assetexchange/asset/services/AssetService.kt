// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/services/AssetService.kt

package com.assetexchange.asset.services

import com.assetexchange.asset.events.AssetCreatedEvent
import com.assetexchange.asset.models.Asset
import com.assetexchange.asset.models.AssetStatus
import com.assetexchange.asset.models.AssetType
import com.assetexchange.asset.repositories.AssetRepository
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class AssetService(
    private val assetRepository: AssetRepository
) {

    fun createAsset(
        providerId: String,
        name: String,
        type: AssetType,
        description: String = ""
    ): Asset {

        require(providerId.isNotBlank()) {
            "providerId cannot be blank"
        }

        require(name.isNotBlank()) {
            "asset name cannot be blank"
        }

        val asset = Asset(
            providerId = providerId.trim(),
            name = name.trim(),
            type = type,
            description = description.trim()
        )

        return assetRepository.save(asset)
    }

    fun getAsset(
        assetId: UUID
    ): Asset {
        return assetRepository.findById(assetId)
            ?: throw NoSuchElementException(
                "Asset not found: $assetId"
            )
    }

    fun listAssets(): List<Asset> {
        return assetRepository.findAll()
    }

    fun listProviderAssets(
        providerId: String
    ): List<Asset> {
        require(providerId.isNotBlank()) {
            "providerId cannot be blank"
        }

        return assetRepository.findByProviderId(
            providerId
        )
    }

    fun updateStatus(
        assetId: UUID,
        status: AssetStatus
    ): Asset {

        val asset = getAsset(assetId)

        return assetRepository.save(
            asset.copy(
                status = status,
                updatedAt = Instant.now()
            )
        )
    }

    fun createEvent(
        assetId: UUID
    ): AssetCreatedEvent {
        return AssetCreatedEvent.from(
            getAsset(assetId)
        )
    }
}