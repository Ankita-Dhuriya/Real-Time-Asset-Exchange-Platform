// Kotlin implementation placeholder: services/reservation/src/test/kotlin/ConcurrencyReservationTest.kt

package com.assetexchange.reservation

import com.assetexchange.reservation.config.ReservationConfig
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.CapacityLockRepository
import com.assetexchange.reservation.repositories.IdempotencyRepository
import com.assetexchange.reservation.repositories.ReservationRepository
import com.assetexchange.reservation.services.ReservationService
import com.assetexchange.reservation.services.ReservationStateMachine
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConcurrencyReservationTest {

    @Test
    fun `concurrent reservations cannot exceed available capacity`() {

        val repository = ReservationRepository()

        val service = ReservationService(
            reservationRepository = repository,
            capacityLockRepository = CapacityLockRepository(),
            idempotencyRepository = IdempotencyRepository(),
            stateMachine = ReservationStateMachine(),
            config = ReservationConfig()
        )

        repository.initializeCapacity(
            assetId = "asset-1",
            capacity = 1
        )

        val executor =
            Executors.newFixedThreadPool(20)

        val startLatch =
            CountDownLatch(1)

        val finishedLatch =
            CountDownLatch(20)

        val successful =
            AtomicInteger(0)

        repeat(20) { index ->

            executor.submit {

                try {

                    startLatch.await()

                    service.createReservation(
                        userId = "user-$index",
                        assetId = "asset-1",
                        start = Instant.parse(
                            "2026-01-02T10:00:00Z"
                        ),
                        end = Instant.parse(
                            "2026-01-02T12:00:00Z"
                        ),
                        quantity = 1,
                        idempotencyKey = "key-$index"
                    )

                    successful.incrementAndGet()

                } catch (_: Exception) {
                    // Expected for losing concurrent requests.
                } finally {
                    finishedLatch.countDown()
                }
            }
        }

        startLatch.countDown()

        assertTrue(
            finishedLatch.await(
                10,
                TimeUnit.SECONDS
            )
        )

        executor.shutdown()

        assertEquals(
            1,
            successful.get()
        )

        assertEquals(
            0,
            repository.getAvailableCapacity("asset-1")
        )
    }

    @Test
    fun `concurrent requests with same idempotency key create only one reservation`() {

        val repository = ReservationRepository()

        val service = ReservationService(
            reservationRepository = repository,
            capacityLockRepository = CapacityLockRepository(),
            idempotencyRepository = IdempotencyRepository(),
            stateMachine = ReservationStateMachine(),
            config = ReservationConfig()
        )

        repository.initializeCapacity(
            assetId = "asset-1",
            capacity = 10
        )

        val executor =
            Executors.newFixedThreadPool(20)

        val startLatch =
            CountDownLatch(1)

        val finishedLatch =
            CountDownLatch(20)

        val reservationIds =
            java.util.concurrent.ConcurrentLinkedQueue<String>()

        repeat(20) {

            executor.submit {

                try {

                    startLatch.await()

                    val reservation =
                        service.createReservation(
                            userId = "user-1",
                            assetId = "asset-1",
                            start = Instant.parse(
                                "2026-01-02T10:00:00Z"
                            ),
                            end = Instant.parse(
                                "2026-01-02T12:00:00Z"
                            ),
                            quantity = 1,
                            idempotencyKey = "same-key"
                        )

                    reservationIds.add(
                        reservation.id
                    )

                } finally {
                    finishedLatch.countDown()
                }
            }
        }

        startLatch.countDown()

        assertTrue(
            finishedLatch.await(
                10,
                TimeUnit.SECONDS
            )
        )

        executor.shutdown()

        assertEquals(
            20,
            reservationIds.size
        )

        assertEquals(
            1,
            reservationIds.distinct().size
        )

        assertEquals(
            9,
            repository.getAvailableCapacity("asset-1")
        )
    }
}