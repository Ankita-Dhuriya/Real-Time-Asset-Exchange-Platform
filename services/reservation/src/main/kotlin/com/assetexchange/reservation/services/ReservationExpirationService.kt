// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/services/ReservationExpirationService.kt

package com.assetexchange.reservation.services

import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.ReservationRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant

@Service
class ReservationExpirationService(
    private val reservationRepository: ReservationRepository,
    private val stateMachine: ReservationStateMachine,
    private val clock: Clock = Clock.systemUTC()
) {

    fun expirePendingReservations(): Int {

        val now = Instant.now(clock)

        val expiredCandidates =
            reservationRepository.findPendingExpiringBefore(now)

        var count = 0

        expiredCandidates.forEach { candidate ->

            reservationRepository.withReservationLock(
                candidate.id
            ) {

                val current =
                    reservationRepository.findById(candidate.id)
                        ?: return@withReservationLock

                /*
                 * Another thread may have confirmed/cancelled the
                 * reservation while the scheduler was processing it.
                 */
                if (
                    current.status != ReservationStatus.PENDING ||
                    current.expiresAt.isAfter(now)
                ) {
                    return@withReservationLock
                }

                stateMachine.validateTransition(
                    current.status,
                    ReservationStatus.EXPIRED
                )

                reservationRepository.increaseCapacity(
                    assetId = current.assetId,
                    quantity = current.quantity
                )

                reservationRepository.save(
                    current.copy(
                        status = ReservationStatus.EXPIRED,
                        updatedAt = now,
                        version = current.version + 1
                    )
                )

                count++
            }
        }

        return count
    }

    fun isExpired(reservation: Reservation): Boolean {
        return reservation.status == ReservationStatus.PENDING &&
            !reservation.expiresAt.isAfter(
                Instant.now(clock)
            )
    }
}