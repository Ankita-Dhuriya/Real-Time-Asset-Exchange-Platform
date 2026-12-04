// Kotlin implementation placeholder: services/reservation/src/test/kotlin/ReservationStateMachineTest.kt

package com.assetexchange.reservation

import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.services.ReservationStateMachine
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReservationStateMachineTest {

    private val stateMachine =
        ReservationStateMachine()

    @Test
    fun `pending can be confirmed`() {

        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED
            )
        )
    }

    @Test
    fun `pending can be cancelled`() {

        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.CANCELLED
            )
        )
    }

    @Test
    fun `pending can expire`() {

        assertTrue(
            stateMachine.canTransition(
                ReservationStatus.PENDING,
                ReservationStatus.EXPIRED
            )
        )
    }

    @Test
    fun `confirmed cannot be cancelled`() {

        assertFalse(
            stateMachine.canTransition(
                ReservationStatus.CONFIRMED,
                ReservationStatus.CANCELLED
            )
        )
    }

    @Test
    fun `confirmed cannot expire`() {

        assertFalse(
            stateMachine.canTransition(
                ReservationStatus.CONFIRMED,
                ReservationStatus.EXPIRED
            )
        )
    }

    @Test
    fun `expired cannot be confirmed`() {

        assertFalse(
            stateMachine.canTransition(
                ReservationStatus.EXPIRED,
                ReservationStatus.CONFIRMED
            )
        )
    }
}