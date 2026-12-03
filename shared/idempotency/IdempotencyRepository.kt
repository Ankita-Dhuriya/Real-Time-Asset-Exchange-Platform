// Kotlin implementation placeholder: shared/idempotency/IdempotencyRepository.kt
package com.assetexchange.shared.idempotency

interface IdempotencyRepository {

    fun find(
        key: String,
        scope: String
    ): IdempotencyKey?

    fun save(
        record: IdempotencyKey
    ): IdempotencyKey

    /**
     * Must be atomic in production.
     *
     * PostgreSQL implementation should use:
     *
     * UNIQUE(scope, idempotency_key)
     */
    fun saveIfAbsent(
        record: IdempotencyKey
    ): IdempotencyKey

    fun delete(
        key: String,
        scope: String
    )
}