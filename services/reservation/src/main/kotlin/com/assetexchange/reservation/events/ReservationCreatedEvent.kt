// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/events/ReservationCreatedEvent.kt

package com.assetexchange.reservation.events

import com.assetexchange.reservation.models.Reservation
import java.time.Instant

data class ReservationCreatedEvent(
    val eventId: String,
    val reservationId: String,
    val userId: String,
    val assetId: String,
    val quantity: Int,
    val start: Instant,
    val end: Instant,
    val occurredAt: Instant
) {

    companion object {

        fun from(
            reservation: Reservation
        ): ReservationCreatedEvent {

            return ReservationCreatedEvent(
                eventId = java.util.UUID.randomUUID().toString(),
                reservationId = reservation.id,
                userId = reservation.userId,
                assetId = reservation.assetId,
                quantity = reservation.quantity,
                start = reservation.start,
                end = reservation.end,
                occurredAt = reservation.createdAt
            )
        }
    }
}