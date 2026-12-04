// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/models/Asset.kt

package com.assetexchange.asset.models

import java.time.Instant
import java.util.UUID

enum class AssetType {
    VEHICLE,
    DRONE,
    GPU_CLUSTER,
    STORAGE,
    SENSOR,
    DELIVERY_CAPACITY,
    INDUSTRIAL_EQUIPMENT,
    OTHER
}

enum class AssetStatus {
    ACTIVE,
    INACTIVE,
    MAINTENANCE
}

data class Asset(
    val id: UUID = UUID.randomUUID(),
    val providerId: String,
    val name: String,
    val type: AssetType,
    val description: String = "",
    val status: AssetStatus = AssetStatus.ACTIVE,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)