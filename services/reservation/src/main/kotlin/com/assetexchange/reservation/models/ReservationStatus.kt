package com.assetexchange.reservation.models

enum class ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    EXPIRED;

    fun isTerminal(): Boolean =
        this == CANCELLED || this == EXPIRED

    fun canTransitionTo(target: ReservationStatus): Boolean =
        when (this) {
            PENDING -> target in setOf(CONFIRMED, CANCELLED, EXPIRED)
            CONFIRMED -> target == CANCELLED
            CANCELLED, EXPIRED -> false
        }
}