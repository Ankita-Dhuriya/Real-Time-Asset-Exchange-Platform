// Kotlin implementation placeholder: shared/messaging/RetryPolicy.kt
package com.assetexchange.shared.messaging

import kotlin.math.min

data class RetryPolicy(
    val maxAttempts: Int = 5,
    val initialDelayMs: Long = 500,
    val maxDelayMs: Long = 30_000,
    val multiplier: Double = 2.0
) {

    init {
        require(maxAttempts > 0)
        require(initialDelayMs >= 0)
        require(maxDelayMs >= initialDelayMs)
        require(multiplier >= 1.0)
    }

    fun delayForAttempt(attempt: Int): Long {
        require(attempt >= 1)

        val exponential =
            initialDelayMs *
                Math.pow(
                    multiplier,
                    (attempt - 1).toDouble()
                )

        return min(
            exponential.toLong(),
            maxDelayMs
        )
    }

    fun shouldRetry(attempt: Int): Boolean =
        attempt < maxAttempts
}