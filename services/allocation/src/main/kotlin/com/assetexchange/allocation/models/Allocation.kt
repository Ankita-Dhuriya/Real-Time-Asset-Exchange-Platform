// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/models/Allocation.kt
package com.assetexchange.allocation.models

import java.time.Instant

data class Allocation(
    val id: String,
    val reservationId: String,
    val assetId: String,
    val providerId: String,
    val resourceId: String,
    val quantity: Int,
    val status: AllocationStatus,
    val createdAt: Instant,
    val updatedAt: Instant,
    val providerReference: String?,
    val failureReason: String?
) {

    init {
        require(id.isNotBlank())
        require(reservationId.isNotBlank())
        require(assetId.isNotBlank())
        require(providerId.isNotBlank())
        require(resourceId.isNotBlank())
        require(quantity > 0)
    }
}