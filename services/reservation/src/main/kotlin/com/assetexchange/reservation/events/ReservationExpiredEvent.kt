// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/events/ReservationExpiredEvent.kt

package com.assetexchange.reservation.events

import com.assetexchange.reservation.models.Reservation
import java.time.Instant
import java.util.UUID

data class ReservationExpiredEvent(
    val eventId: String,
    val reservationId: String,
    val userId: String,
    val assetId: String,
    val quantity: Int,
    val occurredAt: Instant
) {

    companion object {

        fun from(
            reservation: Reservation
        ): ReservationExpiredEvent {

            return ReservationExpiredEvent(
                eventId = UUID.randomUUID().toString(),
                reservationId = reservation.id,
                userId = reservation.userId,
                assetId = reservation.assetId,
                quantity = reservation.quantity,
                occurredAt = reservation.updatedAt
            )
        }
    }
}