// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/models/Reservation.kt

package com.assetexchange.reservation.models

import java.time.Instant

data class Reservation(
    val id: String,
    val userId: String,
    val assetId: String,
    val start: Instant,
    val end: Instant,
    val quantity: Int,
    val status: ReservationStatus,
    val createdAt: Instant,
    val expiresAt: Instant,
    val updatedAt: Instant,
    val version: Long
) {

    init {
        require(id.isNotBlank()) {
            "Reservation ID cannot be blank"
        }

        require(userId.isNotBlank()) {
            "User ID cannot be blank"
        }

        require(assetId.isNotBlank()) {
            "Asset ID cannot be blank"
        }

        require(end.isAfter(start)) {
            "Reservation end must be after start"
        }

        require(quantity > 0) {
            "Reservation quantity must be greater than zero"
        }

        require(!expiresAt.isBefore(createdAt)) {
            "Expiration cannot occur before creation"
        }

        require(version >= 0) {
            "Version cannot be negative"
        }
    }
}