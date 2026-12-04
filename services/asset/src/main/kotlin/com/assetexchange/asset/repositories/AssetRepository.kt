// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/repositories/AssetRepository.kt

package com.assetexchange.asset.repositories

import com.assetexchange.asset.models.Asset
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class AssetRepository {

    private val assets =
        ConcurrentHashMap<UUID, Asset>()

    fun save(asset: Asset): Asset {
        assets[asset.id] = asset
        return asset
    }

    fun findById(id: UUID): Asset? {
        return assets[id]
    }

    fun findAll(): List<Asset> {
        return assets.values
            .sortedBy { it.createdAt }
    }

    fun findByProviderId(
        providerId: String
    ): List<Asset> {
        return assets.values
            .filter {
                it.providerId == providerId
            }
            .sortedBy {
                it.createdAt
            }
    }

    fun deleteAll() {
        assets.clear()
    }
}