package com.assetexchange.shared.messaging

import kotlin.math.min

data class RetryPolicy(
    val maxAttempts: Int = 5,
    val initialDelayMs: Long = 500,
    val maxDelayMs: Long = 30_000,
    val multiplier: Double = 2.0
) {

    init {
        require(maxAttempts > 0) { "maxAttempts must be > 0" }
        require(initialDelayMs >= 0) { "initialDelayMs must be >= 0" }
        require(maxDelayMs >= initialDelayMs) { "maxDelayMs must be >= initialDelayMs" }
        require(multiplier >= 1.0) { "multiplier must be >= 1.0" }
        require(multiplier.isFinite()) { "multiplier must be finite" }
    }

    /**
     * Computes backoff delay in milliseconds for a 1-based attempt number.
     * Guards against floating-point and Long overflow before clamping to maxDelayMs.
     */
    fun delayForAttempt(attempt: Int): Long {
        require(attempt >= 1) { "attempt must be >= 1, got $attempt" }
        if (initialDelayMs == 0L || maxDelayMs == 0L) {
            return 0L
        }

        val exponent = attempt - 1
        val scaledDelay = initialDelayMs.toDouble() * Math.pow(multiplier, exponent.toDouble())

        if (!scaledDelay.isFinite() || scaledDelay >= Long.MAX_VALUE.toDouble()) {
            return maxDelayMs
        }

        return min(scaledDelay.toLong(), maxDelayMs)
    }

    /**
     * Returns true if another retry attempt is permitted after [attempt] total attempts so far.
     */
    fun canRetry(attempt: Int): Boolean {
        require(attempt >= 1) { "attempt must be >= 1, got $attempt" }
        return attempt < maxAttempts
    }

    @Deprecated("Use canRetry(attempt) for clarity on total attempts vs retries", ReplaceWith("canRetry(attempt)"))
    fun shouldRetry(attempt: Int): Boolean = canRetry(attempt)
}