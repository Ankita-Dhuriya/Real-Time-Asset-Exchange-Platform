package com.assetexchange.reservation.services

import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.ReservationRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

@Service
class ReservationExpirationService(
    private val reservationRepository: ReservationRepository,
    private val stateMachine: ReservationStateMachine,
    private val clock: Clock = Clock.systemUTC()
) {

    fun expirePendingReservations(): Int {
        val now = Instant.now(clock)
        val expiredCandidates = reservationRepository.findPendingExpiringBefore(now)
        val expiredCount = AtomicInteger(0)

        expiredCandidates.forEach { candidate ->
            if (expireReservation(candidate.id, now)) {
                expiredCount.incrementAndGet()
            }
        }

        return expiredCount.get()
    }

    /**
     * Atomically transitions a single reservation from PENDING to EXPIRED if it is
     * still PENDING and its expiration deadline has been reached at [atTime].
     * Returns true if expired by this call, or false if already confirmed/cancelled/expired
     * or not yet expired.
     */
    fun expireReservation(
        reservationId: UUID,
        atTime: Instant = Instant.now(clock)
    ): Boolean {
        var transitioned = false

        reservationRepository.withReservationLock(reservationId) {
            val current = reservationRepository.findById(reservationId)
                ?: return@withReservationLock

            if (current.status != ReservationStatus.PENDING) {
                return@withReservationLock
            }

            if (current.expiresAt.isAfter(atTime)) {
                return@withReservationLock
            }

            stateMachine.validateTransition(
                current.status,
                ReservationStatus.EXPIRED
            )

            val expectedVersion = current.version
            val latest = reservationRepository.findById(reservationId)
                ?: return@withReservationLock

            if (latest.status != ReservationStatus.PENDING || latest.version != expectedVersion) {
                return@withReservationLock
            }

            val expiredReservation = latest.copy(
                status = ReservationStatus.EXPIRED,
                updatedAt = atTime,
                version = latest.version + 1
            )

            reservationRepository.save(expiredReservation)
            reservationRepository.increaseCapacity(
                assetId = latest.assetId,
                quantity = latest.quantity
            )
            transitioned = true
        }

        return transitioned
    }

    fun isExpired(reservation: Reservation): Boolean {
        return reservation.status == ReservationStatus.PENDING &&
            !reservation.expiresAt.isAfter(
                Instant.now(clock)
            )
    }
}