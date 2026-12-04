package com.assetexchange.reservation.repositories

import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Repository
class IdempotencyRepository {

    private val records =
        ConcurrentHashMap<String, IdempotencyRecord>()

    fun find(key: String): String? {
        return records[key]?.reservationId
    }

    fun findRecord(key: String): IdempotencyRecord? {
        return records[key]
    }

    fun save(
        key: String,
        reservationId: String,
        requestFingerprint: String? = null,
        expiresAt: Instant? = null
    ) {
        saveIfAbsent(
            key = key,
            reservationId = reservationId,
            requestFingerprint = requestFingerprint,
            expiresAt = expiresAt
        )
    }

    /**
     * Atomically stores [reservationId] for [key] if absent and returns the
     * winning [IdempotencyRecord] (either newly inserted or already present).
     */
    fun saveIfAbsent(
        key: String,
        reservationId: String,
        requestFingerprint: String? = null,
        expiresAt: Instant? = null
    ): IdempotencyRecord {
        val candidate = IdempotencyRecord(
            reservationId = reservationId,
            createdAt = Instant.now(),
            requestFingerprint = requestFingerprint,
            expiresAt = expiresAt
        )
        return records.putIfAbsent(key, candidate) ?: candidate
    }

    fun delete(key: String) {
        records.remove(key)
    }

    fun clear() {
        records.clear()
    }

    data class IdempotencyRecord(
        val reservationId: String,
        val createdAt: Instant,
        val requestFingerprint: String? = null,
        val expiresAt: Instant? = null
    )
}