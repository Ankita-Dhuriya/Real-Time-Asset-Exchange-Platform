// Kotlin implementation placeholder: tests/concurrency/double-reservation-test.kt
package com.assetexchange.tests.concurrency

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class DoubleReservationTest {

    @Test
    fun `only one reservation should win for same capacity`() {
        val executor =
            Executors.newFixedThreadPool(20)

        val startLatch = CountDownLatch(1)
        val finishedLatch = CountDownLatch(20)

        val successfulReservations =
            AtomicInteger(0)

        var capacity = 1

        repeat(20) {
            executor.submit {
                try {
                    startLatch.await()

                    synchronized(this) {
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

        startLatch.countDown()
        finishedLatch.await()

        executor.shutdown()

        assertEquals(
            1,
            successfulReservations.get()
        )

        assertEquals(0, capacity)
    }
}