package com.assetexchange.tests.concurrency

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class ConcurrentCapacityTest {

    @Test
    fun `capacity should never become negative`() {
        val totalCapacity = 100
        val workerCount = 50
        val attemptCount = 1000

        val available = AtomicInteger(totalCapacity)
        val claimed = AtomicInteger(0)

        val executor = Executors.newFixedThreadPool(workerCount)
        val readyLatch = CountDownLatch(attemptCount)
        val start = CountDownLatch(1)
        val finished = CountDownLatch(attemptCount)

        try {
            repeat(attemptCount) {
                executor.submit {
                    try {
                        readyLatch.countDown()
                        val started = start.await(10, TimeUnit.SECONDS)
                        assertTrue(started, "Timed out waiting for start latch")

                        while (true) {
                            val current = available.get()
                            if (current <= 0) {
                                break
                            }

                            if (available.compareAndSet(current, current - 1)) {
                                claimed.incrementAndGet()
                                break
                            }
                        }
                    } finally {
                        finished.countDown()
                    }
                }
            }

            assertTrue(
                readyLatch.await(10, TimeUnit.SECONDS),
                "Timed out waiting for tasks to become ready"
            )
            start.countDown()

            assertTrue(
                finished.await(10, TimeUnit.SECONDS),
                "Timed out waiting for capacity tasks to finish"
            )
        } finally {
            executor.shutdown()
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }
        }

        val remainingCapacity = available.get()
        val totalClaimed = claimed.get()

        assertTrue(remainingCapacity >= 0, "Available capacity became negative: $remainingCapacity")
        assertTrue(remainingCapacity <= totalCapacity, "Available capacity exceeded total: $remainingCapacity")
        assertEquals(totalCapacity, remainingCapacity + totalClaimed)
    }
}