// Kotlin implementation placeholder: shared/idempotency/IdempotencyService.kt
package com.assetexchange.shared.idempotency

import com.assetexchange.shared.errors.ApiException
import com.assetexchange.shared.errors.ErrorCode
import java.security.MessageDigest
import java.time.Clock
import java.time.Instant
import java.util.Base64

class IdempotencyService(
    private val repository: IdempotencyRepository,
    private val clock: Clock = Clock.systemUTC()
) {

    fun begin(
        key: String,
        scope: String,
        requestBody: String
    ): IdempotencyKey {

        require(key.isNotBlank()) {
            "Idempotency key cannot be blank"
        }

        val requestHash = hash(requestBody)

        val existing = repository.find(key, scope)

        if (existing != null) {

            if (existing.requestHash != requestHash) {
                throw ApiException(
                    ErrorCode.IDEMPOTENCY_CONFLICT,
                    "Idempotency key was previously used with a different request"
                )
            }

            if (
                existing.expiresAt != null &&
                Instant.now(clock).isAfter(existing.expiresAt)
            ) {
                repository.delete(key, scope)
            } else {
                return existing
            }
        }

        val record = IdempotencyKey(
            key = key,
            scope = scope,
            requestHash = requestHash,
            createdAt = Instant.now(clock)
        )

        return repository.saveIfAbsent(record)
    }

    fun complete(
        key: String,
        scope: String,
        responseStatus: Int,
        responseBody: String,
        resourceType: String? = null,
        resourceId: String? = null,
        ttlSeconds: Long = 24 * 60 * 60
    ): IdempotencyKey {

        val existing = repository.find(key, scope)
            ?: throw ApiException(
                ErrorCode.INVALID_REQUEST,
                "Idempotency operation was not initialized"
            )

        val completed = existing.copy(
            status = IdempotencyStatus.COMPLETED,
            responseStatus = responseStatus,
            responseBody = responseBody,
            resourceType = resourceType,
            resourceId = resourceId,
            completedAt = Instant.now(clock),
            expiresAt = Instant.now(clock)
                .plusSeconds(ttlSeconds)
        )

        return repository.save(completed)
    }

    fun fail(
        key: String,
        scope: String
    ) {
        repository.find(key, scope)?.let {
            repository.save(
                it.copy(
                    status = IdempotencyStatus.FAILED,
                    completedAt = Instant.now(clock)
                )
            )
        }
    }

    private fun hash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(value.toByteArray(Charsets.UTF_8))

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }
}