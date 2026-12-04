// Kotlin implementation placeholder: tests/unit/reservation/reservation-service-test.kt
package com.assetexchange.tests.unit.reservation

import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.ReservationRepository
import com.assetexchange.reservation.services.ReservationService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ReservationServiceTest {

    private lateinit var repository: FakeReservationRepository
    private lateinit var service: ReservationService

    @BeforeEach
    fun setUp() {
        repository = FakeReservationRepository()
        service = ReservationService(repository)
    }

    @Test
    fun `should create pending reservation`() {
        val reservation = service.create(
            userId = UUID.randomUUID(),
            assetId = UUID.randomUUID(),
            quantity = 2,
            start = Instant.now().plusSeconds(3600),
            end = Instant.now().plusSeconds(7200)
        )

        assertNotNull(reservation.id)
        assertEquals(2, reservation.quantity)
        assertEquals(
            ReservationStatus.PENDING,
            reservation.status
        )
    }

    @Test
    fun `should reject zero quantity`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.create(
                userId = UUID.randomUUID(),
                assetId = UUID.randomUUID(),
                quantity = 0,
                start = Instant.now().plusSeconds(3600),
                end = Instant.now().plusSeconds(7200)
            )
        }
    }

    @Test
    fun `should reject invalid reservation window`() {
        val start = Instant.now().plusSeconds(7200)
        val end = Instant.now().plusSeconds(3600)

        assertThrows(IllegalArgumentException::class.java) {
            service.create(
                userId = UUID.randomUUID(),
                assetId = UUID.randomUUID(),
                quantity = 1,
                start = start,
                end = end
            )
        }
    }

    @Test
    fun `should retrieve reservation`() {
        val created = service.create(
            userId = UUID.randomUUID(),
            assetId = UUID.randomUUID(),
            quantity = 1,
            start = Instant.now().plusSeconds(3600),
            end = Instant.now().plusSeconds(7200)
        )

        val result = service.getById(created.id)

        assertEquals(created.id, result.id)
    }

    private class FakeReservationRepository : ReservationRepository {

        private val reservations = mutableMapOf<UUID, Reservation>()

        override fun save(reservation: Reservation): Reservation {
            reservations[reservation.id] = reservation
            return reservation
        }

        override fun findById(id: UUID): Reservation? {
            return reservations[id]
        }

        override fun findByUserId(userId: UUID): List<Reservation> {
            return reservations.values
                .filter { it.userId == userId }
        }

        override fun findByStatus(
            status: ReservationStatus
        ): List<Reservation> {
            return reservations.values
                .filter { it.status == status }
        }

        override fun deleteAll() {
            reservations.clear()
        }
    }
}