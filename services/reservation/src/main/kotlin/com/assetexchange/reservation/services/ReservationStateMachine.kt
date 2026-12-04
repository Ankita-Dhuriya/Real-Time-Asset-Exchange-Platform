package com.assetexchange.reservation.services

import com.assetexchange.reservation.models.ReservationStatus
import org.springframework.stereotype.Component

@Component
class ReservationStateMachine {

    private val transitions: Map<ReservationStatus, Set<ReservationStatus>> =
        mapOf(
            ReservationStatus.PENDING to setOf(
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED,
                ReservationStatus.EXPIRED
            ),
            ReservationStatus.CONFIRMED to setOf(
                ReservationStatus.CANCELLED
            ),
            ReservationStatus.CANCELLED to emptySet(),
            ReservationStatus.EXPIRED to emptySet()
        )

    fun canTransition(
        from: ReservationStatus,
        to: ReservationStatus
    ): Boolean {
        if (from.isTerminal() && to != from) {
            return false
        }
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