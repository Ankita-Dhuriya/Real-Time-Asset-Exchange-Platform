// Kotlin implementation placeholder: tests/unit/reservation/state-machine-test.kt
package com.assetexchange.tests.unit.reservation

import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.services.ReservationStateMachine
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ReservationStateMachineTest {

    private val stateMachine = ReservationStateMachine()

    @Test
    fun `pending can transition to confirmed`() {
        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED
            )
        )
    }

    @Test
    fun `pending can transition to cancelled`() {
        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.CANCELLED
            )
        )
    }

    @Test
    fun `pending can transition to expired`() {
        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.EXPIRED
            )
        )
    }

    @Test
    fun `confirmed can transition to cancelled`() {
        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED
            )
        )
    }

    @Test
    fun `cancelled cannot transition back to confirmed`() {
        assertFalse(
            stateMachine.canTransition(
                ReservationStatus.CANCELLED,
                ReservationStatus.CONFIRMED
            )
        )
    }

    @Test
    fun `expired cannot transition back to pending`() {
        assertFalse(
            stateMachine.canTransition(
                ReservationStatus.EXPIRED,
                ReservationStatus.PENDING
            )
        )
    }

    @Test
    fun `same state transition is rejected`() {
        assertFalse(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.PENDING
            )
        )
    }
}