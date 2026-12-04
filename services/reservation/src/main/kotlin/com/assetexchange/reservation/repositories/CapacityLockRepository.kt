// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/repositories/CapacityLockRepository.kt

package com.assetexchange.reservation.repositories

import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

@Repository
class CapacityLockRepository {

    private val locks =
        ConcurrentHashMap<String, ReentrantLock>()

    fun <T> withLock(
        assetId: String,
        operation: () -> T
    ): T {

        val lock =
            locks.computeIfAbsent(assetId) {
                ReentrantLock()
            }

        return lock.withLock {
            operation()
        }
    }

    fun clear() {
        locks.clear()
    }
}