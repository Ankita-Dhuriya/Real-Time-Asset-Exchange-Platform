// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/repositories/IdempotencyRepository.kt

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

    fun save(
        key: String,
        reservationId: String
    ) {
        records.putIfAbsent(
            key,
            IdempotencyRecord(
                reservationId = reservationId,
                createdAt = Instant.now()
            )
        )
    }

    fun delete(key: String) {
        records.remove(key)
    }

    fun clear() {
        records.clear()
    }

    data class IdempotencyRecord(
        val reservationId: String,
        val createdAt: Instant
    )
}