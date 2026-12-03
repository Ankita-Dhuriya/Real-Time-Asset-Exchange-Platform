// Kotlin implementation placeholder: shared/idempotency/IdempotencyKey.kt
package com.assetexchange.shared.idempotency

import java.time.Instant

data class IdempotencyKey(
    val key: String,
    val scope: String,
    val requestHash: String,
    val status: IdempotencyStatus = IdempotencyStatus.PROCESSING,
    val responseStatus: Int? = null,
    val responseBody: String? = null,
    val resourceType: String? = null,
    val resourceId: String? = null,
    val createdAt: Instant = Instant.now(),
    val completedAt: Instant? = null,
    val expiresAt: Instant? = null
)

enum class IdempotencyStatus {
    PROCESSING,
    COMPLETED,
    FAILED
}