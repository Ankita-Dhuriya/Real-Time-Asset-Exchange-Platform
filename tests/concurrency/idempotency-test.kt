// Kotlin implementation placeholder: tests/concurrency/idempotency-test.kt
package com.assetexchange.tests.concurrency

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class IdempotencyTest {

    @Test
    fun `same idempotency key should execute only once`() {
        val executor =
            Executors.newFixedThreadPool(50)

        val idempotencyKeys =
            ConcurrentHashMap.newKeySet<String>()

        val executionCount =
            AtomicInteger(0)

        val start =
            CountDownLatch(1)

        val finished =
            CountDownLatch(100)

        repeat(100) {
            executor.submit {
                try {
                    start.await()

                    val key = "reservation-key-123"

                    if (idempotencyKeys.add(key)) {
                        executionCount.incrementAndGet()
                    }
                } finally {
                    finished.countDown()
                }
            }
        }

        start.countDown()
        finished.await()

        executor.shutdown()

        assertEquals(
            1,
            executionCount.get()
        )
    }
}