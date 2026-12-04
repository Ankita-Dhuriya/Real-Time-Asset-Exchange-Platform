// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/models/AssetSearchDocument.kt

package com.assetexchange.marketplace.models

import java.time.Instant

data class AssetSearchDocument(
    val assetId: String,
    val providerId: String,
    val name: String,
    val description: String?,
    val assetType: String,
    val status: String,
    val totalCapacity: Int,
    val availableCapacity: Int,
    val reservedCapacity: Int,
    val availabilityWindows: List<AvailabilityWindow>,
    val indexedAt: Instant = Instant.now()
) {

    init {
        require(assetId.isNotBlank()) {
            "Asset ID cannot be blank"
        }

        require(providerId.isNotBlank()) {
            "Provider ID cannot be blank"
        }

        require(name.isNotBlank()) {
            "Asset name cannot be blank"
        }

        require(totalCapacity >= 0) {
            "Total capacity cannot be negative"
        }

        require(availableCapacity >= 0) {
            "Available capacity cannot be negative"
        }

        require(reservedCapacity >= 0) {
            "Reserved capacity cannot be negative"
        }

        require(
            availableCapacity + reservedCapacity <= totalCapacity
        ) {
            "Available plus reserved capacity cannot exceed total capacity"
        }
    }
}

data class AvailabilityWindow(
    val start: Instant,
    val end: Instant
) {

    init {
        require(end.isAfter(start)) {
            "Availability window end must be after start"
        }
    }

    fun contains(
        requestedStart: Instant,
        requestedEnd: Instant
    ): Boolean {
        return start <= requestedStart &&
            end >= requestedEnd
    }
}