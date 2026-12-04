// Kotlin implementation placeholder: services/reservation/src/test/kotlin/CancellationServiceTest.kt

package com.assetexchange.reservation

import com.assetexchange.reservation.config.ReservationConfig
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.CapacityLockRepository
import com.assetexchange.reservation.repositories.IdempotencyRepository
import com.assetexchange.reservation.repositories.ReservationRepository
import com.assetexchange.reservation.services.CancellationService
import com.assetexchange.reservation.services.ReservationService
import com.assetexchange.reservation.services.ReservationStateMachine
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals

class CancellationServiceTest {

    private lateinit var repository: ReservationRepository
    private lateinit var reservationService: ReservationService
    private lateinit var cancellationService: CancellationService

    private val clock =
        Clock.fixed(
            Instant.parse("2026-01-01T10:00:00Z"),
            ZoneOffset.UTC
        )

    @BeforeEach
    fun setup() {

        repository = ReservationRepository()

        val capacityLocks = CapacityLockRepository()

        reservationService = ReservationService(
            reservationRepository = repository,
            capacityLockRepository = capacityLocks,
            idempotencyRepository = IdempotencyRepository(),
            stateMachine = ReservationStateMachine(),
            config = ReservationConfig(),
            clock = clock
        )

        cancellationService = CancellationService(
            reservationRepository = repository,
            capacityLockRepository = capacityLocks,
            stateMachine = ReservationStateMachine(),
            clock = clock
        )

        repository.initializeCapacity(
            "asset-1",
            10
        )
    }

    @Test
    fun `cancelling pending reservation releases capacity`() {

        val reservation =
            reservationService.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 3,
                idempotencyKey = "key-1"
            )

        assertEquals(
            7,
            repository.getAvailableCapacity("asset-1")
        )

        val cancelled =
            cancellationService.cancelReservation(
                reservation.id
            )

        assertEquals(
            ReservationStatus.CANCELLED,
            cancelled.status
        )

        assertEquals(
            10,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `cancelled reservation cannot be cancelled again`() {

        val reservation =
            reservationService.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 2,
                idempotencyKey = "key-1"
            )

        cancellationService.cancelReservation(
            reservation.id
        )

        kotlin.test.assertFailsWith<IllegalArgumentException> {

            cancellationService.cancelReservation(
                reservation.id
            )
        }

        assertEquals(
            10,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `confirmed reservation cannot be cancelled`() {

        val reservation =
            reservationService.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 2,
                idempotencyKey = "key-1"
            )

        reservationService.confirmReservation(
            reservation.id
        )

        kotlin.test.assertFailsWith<IllegalArgumentException> {

            cancellationService.cancelReservation(
                reservation.id
            )
        }

        assertEquals(
            8,
            repository.getAvailableCapacity("asset-1")
        )
    }
}