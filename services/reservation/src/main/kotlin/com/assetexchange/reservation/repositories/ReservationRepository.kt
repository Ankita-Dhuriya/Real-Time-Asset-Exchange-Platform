// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/repositories/ReservationRepository.kt

package com.assetexchange.reservation.repositories

import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.models.ReservationStatus
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

@Repository
class ReservationRepository {

    private val reservations =
        ConcurrentHashMap<String, Reservation>()

    private val reservationLocks =
        ConcurrentHashMap<String, ReentrantLock>()

    private val capacities =
        ConcurrentHashMap<String, Int>()

    fun save(reservation: Reservation): Reservation {
        reservations[reservation.id] = reservation
        return reservation
    }

    fun findById(id: String): Reservation? {
        return reservations[id]
    }

    fun findByUserId(userId: String): List<Reservation> {
        return reservations.values
            .filter { it.userId == userId }
            .sortedByDescending { it.createdAt }
    }

    fun findPendingExpiringBefore(
        timestamp: Instant
    ): List<Reservation> {

        return reservations.values
            .filter {
                it.status == ReservationStatus.PENDING &&
                    !it.expiresAt.isAfter(timestamp)
            }
    }

    fun initializeCapacity(
        assetId: String,
        capacity: Int
    ) {
        require(capacity >= 0) {
            "Capacity cannot be negative"
        }

        capacities.putIfAbsent(assetId, capacity)
    }

    fun getAvailableCapacity(assetId: String): Int {
        return capacities[assetId] ?: 0
    }

    fun decreaseCapacity(
        assetId: String,
        quantity: Int
    ) {

        require(quantity > 0)

        val current = getAvailableCapacity(assetId)

        require(current >= quantity) {
            "Insufficient capacity"
        }

        capacities[assetId] = current - quantity
    }

    fun increaseCapacity(
        assetId: String,
        quantity: Int
    ) {

        require(quantity > 0)

        capacities.compute(
            assetId
        ) { _, current ->
            (current ?: 0) + quantity
        }
    }

    fun withReservationLock(
        reservationId: String,
        operation: () -> Reservation
    ): Reservation {

        val lock =
            reservationLocks.computeIfAbsent(
                reservationId
            ) {
                ReentrantLock()
            }

        return lock.withLock {
            operation()
        }
    }

    fun deleteAll() {
        reservations.clear()
        capacities.clear()
        reservationLocks.clear()
    }
}