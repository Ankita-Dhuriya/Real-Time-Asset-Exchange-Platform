// Kotlin implementation placeholder: services/reservation/src/test/kotlin/ReservationServiceTest.kt

package com.assetexchange.reservation

import com.assetexchange.reservation.config.ReservationConfig
import com.assetexchange.reservation.repositories.CapacityLockRepository
import com.assetexchange.reservation.repositories.IdempotencyRepository
import com.assetexchange.reservation.repositories.ReservationRepository
import com.assetexchange.reservation.services.ReservationService
import com.assetexchange.reservation.services.ReservationStateMachine
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReservationServiceTest {

    private lateinit var repository: ReservationRepository
    private lateinit var service: ReservationService

    private val clock =
        Clock.fixed(
            Instant.parse("2026-01-01T10:00:00Z"),
            ZoneOffset.UTC
        )

    @BeforeEach
    fun setup() {

        repository = ReservationRepository()

        val locks = CapacityLockRepository()
        val idempotency = IdempotencyRepository()

        val config = ReservationConfig()

        service = ReservationService(
            reservationRepository = repository,
            capacityLockRepository = locks,
            idempotencyRepository = idempotency,
            stateMachine = ReservationStateMachine(),
            config = config,
            clock = clock
        )

        repository.initializeCapacity(
            assetId = "asset-1",
            capacity = 10
        )
    }

    @Test
    fun `should create pending reservation`() {

        val reservation =
            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 2,
                idempotencyKey = "key-1"
            )

        assertEquals("user-1", reservation.userId)
        assertEquals("asset-1", reservation.assetId)
        assertEquals(2, reservation.quantity)
        assertEquals(
            com.assetexchange.reservation.models.ReservationStatus.PENDING,
            reservation.status
        )

        assertEquals(
            8,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `should confirm reservation`() {

        val created =
            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 2,
                idempotencyKey = "key-1"
            )

        val confirmed =
            service.confirmReservation(created.id)

        assertEquals(
            com.assetexchange.reservation.models.ReservationStatus.CONFIRMED,
            confirmed.status
        )

        assertEquals(
            8,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `should return same reservation for duplicate idempotency key`() {

        val first =
            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 2,
                idempotencyKey = "same-key"
            )

        val second =
            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 2,
                idempotencyKey = "same-key"
            )

        assertEquals(first.id, second.id)

        assertEquals(
            8,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `should reject insufficient capacity`() {

        kotlin.test.assertFailsWith<IllegalStateException> {

            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 11,
                idempotencyKey = "key-1"
            )
        }

        assertEquals(
            10,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `should reject invalid time range`() {

        kotlin.test.assertFailsWith<IllegalArgumentException> {

            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T12:00:00Z"),
                end = Instant.parse("2026-01-02T10:00:00Z"),
                quantity = 1,
                idempotencyKey = "key-1"
            )
        }
    }

    @Test
    fun `confirmed reservation should have incremented version`() {

        val created =
            service.createReservation(
                userId = "user-1",
                assetId = "asset-1",
                start = Instant.parse("2026-01-02T10:00:00Z"),
                end = Instant.parse("2026-01-02T12:00:00Z"),
                quantity = 1,
                idempotencyKey = "key-1"
            )

        val confirmed =
            service.confirmReservation(created.id)

        assertNotEquals(
            created.version,
            confirmed.version
        )

        assertTrue(
            confirmed.version > created.version
        )
    }
}