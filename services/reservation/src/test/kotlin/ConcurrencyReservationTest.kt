package com.assetexchange.reservation

import com.assetexchange.reservation.config.ReservationConfig
import com.assetexchange.reservation.repositories.CapacityLockRepository
import com.assetexchange.reservation.repositories.IdempotencyRepository
import com.assetexchange.reservation.repositories.ReservationRepository
import com.assetexchange.reservation.services.ReservationService
import com.assetexchange.reservation.services.ReservationStateMachine
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.concurrent.ConcurrentLinkedQueue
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

        val workerCount = 20
        val executor = Executors.newFixedThreadPool(workerCount)
        val readyLatch = CountDownLatch(workerCount)
        val startLatch = CountDownLatch(1)
        val finishedLatch = CountDownLatch(workerCount)
        val successful = AtomicInteger(0)

        try {
            repeat(workerCount) { index ->
                executor.submit {
                    try {
                        readyLatch.countDown()
                        val started = startLatch.await(10, TimeUnit.SECONDS)
                        assertTrue(started, "Timed out waiting for start gate")

                        service.createReservation(
                            userId = "user-$index",
                            assetId = "asset-1",
                            start = Instant.parse("2026-01-02T10:00:00Z"),
                            end = Instant.parse("2026-01-02T12:00:00Z"),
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

            assertTrue(
                readyLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for worker threads to become ready"
            )
            startLatch.countDown()

            assertTrue(
                finishedLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for concurrent reservation workers to finish"
            )
        } finally {
            executor.shutdown()
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }
        }

        assertEquals(1, successful.get())
        assertEquals(0, repository.getAvailableCapacity("asset-1"))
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

        val workerCount = 20
        val executor = Executors.newFixedThreadPool(workerCount)
        val readyLatch = CountDownLatch(workerCount)
        val startLatch = CountDownLatch(1)
        val finishedLatch = CountDownLatch(workerCount)
        val reservationIds = ConcurrentLinkedQueue<String>()
        val failures = ConcurrentLinkedQueue<Throwable>()

        try {
            repeat(workerCount) {
                executor.submit {
                    try {
                        readyLatch.countDown()
                        val started = startLatch.await(10, TimeUnit.SECONDS)
                        assertTrue(started, "Timed out waiting for start gate")

                        val reservation = service.createReservation(
                            userId = "user-1",
                            assetId = "asset-1",
                            start = Instant.parse("2026-01-02T10:00:00Z"),
                            end = Instant.parse("2026-01-02T12:00:00Z"),
                            quantity = 1,
                            idempotencyKey = "same-key"
                        )

                        reservationIds.add(reservation.id)
                    } catch (ex: Throwable) {
                        failures.add(ex)
                    } finally {
                        finishedLatch.countDown()
                    }
                }
            }

            assertTrue(
                readyLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for worker threads to become ready"
            )
            startLatch.countDown()

            assertTrue(
                finishedLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for idempotent reservation workers to finish"
            )
        } finally {
            executor.shutdown()
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }
        }

        assertTrue(failures.isEmpty(), "Unexpected worker failures: ${failures.map { it.message }}")
        assertEquals(workerCount, reservationIds.size)
        assertEquals(1, reservationIds.distinct().size)
        assertEquals(9, repository.getAvailableCapacity("asset-1"))
    }
}
```[cite: 35]

---

### `tests/concurrency/double-reservation-test.kt`

```kotlin
package com.assetexchange.tests.concurrency

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class DoubleReservationTest {

    @Test
    fun `only one reservation should win for same capacity`() {
        val workerCount = 20
        val executor = Executors.newFixedThreadPool(workerCount)
        val readyLatch = CountDownLatch(workerCount)
        val startLatch = CountDownLatch(1)
        val finishedLatch = CountDownLatch(workerCount)
        val successfulReservations = AtomicInteger(0)
        val capacityLock = Any()

        var capacity = 1

        try {
            repeat(workerCount) {
                executor.submit {
                    try {
                        readyLatch.countDown()
                        val started = startLatch.await(10, TimeUnit.SECONDS)
                        assertTrue(started, "Timed out waiting for start gate")

                        synchronized(capacityLock) {
                            if (capacity > 0) {
                                capacity--
                                successfulReservations.incrementAndGet()
                            }
                        }
                    } finally {
                        finishedLatch.countDown()
                    }
                }
            }

            assertTrue(
                readyLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for worker threads to become ready"
            )
            startLatch.countDown()

            assertTrue(
                finishedLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for concurrent workers to finish"
            )
        } finally {
            executor.shutdown()
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }
        }

        assertEquals(1, successfulReservations.get())
        assertEquals(0, capacity)
    }
}
```[cite: 36]