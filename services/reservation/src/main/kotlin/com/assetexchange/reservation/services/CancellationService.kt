// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/services/CancellationService.kt

package com.assetexchange.reservation.services

import com.assetexchange.reservation.events.ReservationCancelledEvent
import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.ReservationRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant

@Service
class CancellationService(
    private val reservationRepository: ReservationRepository,
    private val capacityLockRepository: com.assetexchange.reservation.repositories.CapacityLockRepository,
    private val stateMachine: ReservationStateMachine,
    private val clock: Clock = Clock.systemUTC()
) {

    fun cancelReservation(reservationId: String): Reservation {

        return reservationRepository.withReservationLock(
            reservationId
        ) {

            val reservation =
                reservationRepository.findById(reservationId)
                    ?: throw NoSuchElementException(
                        "Reservation not found: $reservationId"
                    )

            stateMachine.validateTransition(
                reservation.status,
                ReservationStatus.CANCELLED
            )

            capacityLockRepository.withLock(
                reservation.assetId
            ) {

                reservationRepository.increaseCapacity(
                    assetId = reservation.assetId,
                    quantity = reservation.quantity
                )

                val cancelled = reservation.copy(
                    status = ReservationStatus.CANCELLED,
                    updatedAt = Instant.now(clock),
                    version = reservation.version + 1
                )

                reservationRepository.save(cancelled)

                ReservationCancelledEvent.from(cancelled)

                cancelled
            }
        }
    }
}