// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/services/ReservationStateMachine.kt

package com.assetexchange.reservation.services

import com.assetexchange.reservation.models.ReservationStatus
import org.springframework.stereotype.Component

@Component
class ReservationStateMachine {

    private val transitions =
        mapOf(
            ReservationStatus.PENDING to setOf(
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED,
                ReservationStatus.EXPIRED
            ),

            ReservationStatus.CONFIRMED to emptySet(),

            ReservationStatus.CANCELLED to emptySet(),

            ReservationStatus.EXPIRED to emptySet()
        )

    fun canTransition(
        from: ReservationStatus,
        to: ReservationStatus
    ): Boolean {
        return transitions[from]?.contains(to) == true
    }

    fun validateTransition(
        from: ReservationStatus,
        to: ReservationStatus
    ) {
        require(canTransition(from, to)) {
            "Invalid reservation transition: $from -> $to"
        }
    }
}