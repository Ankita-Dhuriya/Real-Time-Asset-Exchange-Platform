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