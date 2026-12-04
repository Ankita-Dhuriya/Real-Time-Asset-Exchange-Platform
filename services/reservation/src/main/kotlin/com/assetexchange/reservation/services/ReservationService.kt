package com.assetexchange.reservation.services

import com.assetexchange.reservation.events.ReservationConfirmedEvent
import com.assetexchange.reservation.events.ReservationCreatedEvent
import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.models.ReservationStatus
import com.assetexchange.reservation.repositories.CapacityLockRepository
import com.assetexchange.reservation.repositories.IdempotencyRepository
import com.assetexchange.reservation.repositories.ReservationRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val capacityLockRepository: CapacityLockRepository,
    private val idempotencyRepository: IdempotencyRepository,
    private val stateMachine: ReservationStateMachine,
    private val config: ReservationConfig,
    private val clock: Clock = Clock.systemUTC()
) {

    fun createReservation(
        userId: String,
        assetId: String,
        start: Instant,
        end: Instant,
        quantity: Int,
        idempotencyKey: String
    ): Reservation {

        require(userId.isNotBlank()) {
            "User ID cannot be blank"
        }

        require(assetId.isNotBlank()) {
            "Asset ID cannot be blank"
        }

        require(idempotencyKey.isNotBlank()) {
            "Idempotency key cannot be blank"
        }

        require(end.isAfter(start)) {
            "Reservation end must be after start"
        }

        require(quantity > 0) {
            "Reservation quantity must be greater than zero"
        }

        val normalizedKey = idempotencyKey.trim()
        val fingerprint = buildFingerprint(
            userId = userId,
            assetId = assetId,
            start = start,
            end = end,
            quantity = quantity
        )
        val now = Instant.now(clock)

        resolveExistingReservation(
            key = normalizedKey,
            fingerprint = fingerprint,
            now = now
        )?.let { return it }

        return capacityLockRepository.withLock(assetId) {

            /*
             * Re-check idempotency inside the lock so concurrent retries
             * with the same Idempotency-Key return the single reservation.
             */
            resolveExistingReservation(
                key = normalizedKey,
                fingerprint = fingerprint,
                now = now
            )?.let { return@withLock it }

            val currentCapacity =
                reservationRepository.getAvailableCapacity(assetId)

            if (currentCapacity < quantity) {
                throw IllegalStateException(
                    "Insufficient capacity for asset $assetId"
                )
            }

            reservationRepository.decreaseCapacity(
                assetId = assetId,
                quantity = quantity
            )

            val reservation = Reservation(
                id = UUID.randomUUID().toString(),
                userId = userId,
                assetId = assetId,
                start = start,
                end = end,
                quantity = quantity,
                status = ReservationStatus.PENDING,
                createdAt = now,
                expiresAt = now.plus(config.pendingReservationTtl),
                updatedAt = now,
                version = 0
            )

            reservationRepository.save(reservation)

            val storedRecord = idempotencyRepository.saveIfAbsent(
                key = normalizedKey,
                reservationId = reservation.id,
                requestFingerprint = fingerprint,
                expiresAt = now.plus(config.idempotencyTtl)
            )

            if (storedRecord.reservationId != reservation.id) {
                reservationRepository.increaseCapacity(
                    assetId = assetId,
                    quantity = quantity
                )
                reservationRepository.deleteById(reservation.id)
                return@withLock reservationRepository.findById(storedRecord.reservationId)
                    ?: throw IllegalStateException(
                        "Idempotency record references missing reservation"
                    )
            }

            ReservationCreatedEvent.from(reservation)

            reservation
        }
    }

    private fun resolveExistingReservation(
        key: String,
        fingerprint: String,
        now: Instant
    ): Reservation? {
        val record = idempotencyRepository.findRecord(key) ?: return null

        if (record.expiresAt != null && now.isAfter(record.expiresAt)) {
            idempotencyRepository.delete(key)
            return null
        }

        if (record.requestFingerprint != null && record.requestFingerprint != fingerprint) {
            throw IllegalStateException(
                "Idempotency key '$key' was already used with different reservation parameters"
            )
        }

        return reservationRepository.findById(record.reservationId)
            ?: throw IllegalStateException(
                "Idempotency record references missing reservation"
            )
    }

    private fun buildFingerprint(
        userId: String,
        assetId: String,
        start: Instant,
        end: Instant,
        quantity: Int
    ): String = "$userId|$assetId|$start|$end|$quantity"

    fun getReservation(reservationId: String): Reservation {
        return reservationRepository.findById(reservationId)
            ?: throw NoSuchElementException(
                "Reservation not found: $reservationId"
            )
    }

    fun confirmReservation(reservationId: String): Reservation {

        return reservationRepository.withReservationLock(
            reservationId
        ) {

            val reservation = getReservation(reservationId)

            val now = Instant.now(clock)

            if (
                reservation.status == ReservationStatus.PENDING &&
                !now.isBefore(reservation.expiresAt)
            ) {
                expireInternal(reservation)
            }

            val current = getReservation(reservationId)

            stateMachine.validateTransition(
                current.status,
                ReservationStatus.CONFIRMED
            )

            val updated = current.copy(
                status = ReservationStatus.CONFIRMED,
                updatedAt = now,
                version = current.version + 1
            )

            reservationRepository.save(updated)

            ReservationConfirmedEvent.from(updated)

            updated
        }
    }

    internal fun expireInternal(
        reservation: Reservation
    ): Reservation {

        stateMachine.validateTransition(
            reservation.status,
            ReservationStatus.EXPIRED
        )

        capacityLockRepository.withLock(reservation.assetId) {

            reservationRepository.increaseCapacity(
                assetId = reservation.assetId,
                quantity = reservation.quantity
            )

            val expired = reservation.copy(
                status = ReservationStatus.EXPIRED,
                updatedAt = Instant.now(clock),
                version = reservation.version + 1
            )

            reservationRepository.save(expired)

            expired
        }
    }

    internal fun releaseCapacity(
        reservation: Reservation
    ) {

        capacityLockRepository.withLock(reservation.assetId) {

            reservationRepository.increaseCapacity(
                assetId = reservation.assetId,
                quantity = reservation.quantity
            )
        }
    }
}