// Kotlin implementation placeholder: tests/concurrency/concurrent-capacity-test.kt
package com.assetexchange.tests.concurrency

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class ConcurrentCapacityTest {

    @Test
    fun `capacity should never become negative`() {
        val totalCapacity = 100

        val available =
            AtomicInteger(totalCapacity)

        val executor =
            Executors.newFixedThreadPool(50)

        val start = CountDownLatch(1)
        val finished = CountDownLatch(1000)

        repeat(1000) {
            executor.submit {
                try {
                    start.await()

                    while (true) {
                        val current =
                            available.get()

                        if (current <= 0) {
                            break
                        }

                        if (
                            available.compareAndSet(
                                current,
                                current - 1
                            )
                        ) {
                            break
                        }
                    }
                } finally {
                    finished.countDown()
                }
            }
        }

        start.countDown()
        finished.await()
        executor.shutdown()

        assertTrue(
            available.get() >= 0
        )

        assertTrue(
            available.get() <= totalCapacity
        )
    }
}