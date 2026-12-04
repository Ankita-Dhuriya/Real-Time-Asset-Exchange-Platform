// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/models/ReservationStateTransition.kt

package com.assetexchange.reservation.models

import java.time.Instant

data class ReservationStateTransition(
    val reservationId: String,
    val from: ReservationStatus,
    val to: ReservationStatus,
    val timestamp: Instant,
    val version: Long
)