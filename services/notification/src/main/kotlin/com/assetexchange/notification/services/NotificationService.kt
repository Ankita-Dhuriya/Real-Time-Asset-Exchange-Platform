// Kotlin implementation placeholder: services/notification/src/main/kotlin/com/assetexchange/notification/services/NotificationService.kt

package com.assetexchange.notification.services

import com.assetexchange.notification.config.NotificationConfig
import com.assetexchange.notification.senders.EmailSender
import com.assetexchange.notification.senders.PushNotificationSender
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class NotificationService(
    private val emailSender: EmailSender,
    private val pushSender: PushNotificationSender,
    private val config: NotificationConfig,
    private val clock: Clock = Clock.systemUTC()
) {

    private val processedEvents =
        ConcurrentHashMap.newKeySet<String>()

    private val deliveryLog =
        ConcurrentHashMap<String, DeliveryRecord>()

    fun handle(event: NotificationEvent): DeliverySummary {
        validate(event)

        /*
         * Event IDs are the idempotency key.
         *
         * In production this should be persisted transactionally
         * with the delivery state.
         */
        if (!processedEvents.add(event.eventId)) {
            return DeliverySummary(
                eventId = event.eventId,
                duplicate = true,
                emailSent = false,
                pushSent = false
            )
        }

        val message =
            event.message
                ?: defaultMessage(
                    event.eventType,
                    event.reservationId
                )

        val emailSent =
            if (
                config.emailEnabled &&
                !event.email.isNullOrBlank()
            ) {
                emailSender.send(
                    recipient = event.email,
                    subject = subjectFor(event.eventType),
                    body = message
                )
            } else {
                false
            }

        val pushSent =
            if (
                config.pushEnabled &&
                !event.pushToken.isNullOrBlank()
            ) {
                pushSender.send(
                    token = event.pushToken,
                    title = subjectFor(event.eventType),
                    body = message
                )
            } else {
                false
            }

        val record = DeliveryRecord(
            id = UUID.randomUUID().toString(),
            eventId = event.eventId,
            userId = event.userId,
            reservationId = event.reservationId,
            eventType = event.eventType,
            createdAt = Instant.now(clock),
            emailSent = emailSent,
            pushSent = pushSent
        )

        deliveryLog[event.eventId] = record

        return DeliverySummary(
            eventId = event.eventId,
            duplicate = false,
            emailSent = emailSent,
            pushSent = pushSent
        )
    }

    fun findDelivery(eventId: String): DeliveryRecord? =
        deliveryLog[eventId]

    fun processedEventCount(): Int =
        processedEvents.size

    private fun validate(event: NotificationEvent) {
        require(event.eventId.isNotBlank()) {
            "eventId must not be blank"
        }

        require(event.eventType.isNotBlank()) {
            "eventType must not be blank"
        }

        require(event.userId.isNotBlank()) {
            "userId must not be blank"
        }

        require(event.reservationId.isNotBlank()) {
            "reservationId must not be blank"
        }
    }

    private fun subjectFor(eventType: String): String =
        when (eventType) {
            "RESERVATION_CREATED" ->
                "Reservation created"

            "RESERVATION_CONFIRMED" ->
                "Reservation confirmed"

            "RESERVATION_CANCELLED" ->
                "Reservation cancelled"

            "RESERVATION_EXPIRED" ->
                "Reservation expired"

            "ALLOCATION_CREATED" ->
                "Allocation started"

            "ALLOCATION_COMPLETED" ->
                "Allocation completed"

            "ALLOCATION_FAILED" ->
                "Allocation failed"

            else ->
                "Asset Exchange update"
        }

    private fun defaultMessage(
        eventType: String,
        reservationId: String
    ): String =
        "${subjectFor(eventType)} for reservation $reservationId."

    data class NotificationEvent(
        val eventId: String,
        val eventType: String,
        val userId: String,
        val reservationId: String,
        val assetId: String? = null,
        val message: String? = null,
        val email: String? = null,
        val pushToken: String? = null
    )

    data class DeliverySummary(
        val eventId: String,
        val duplicate: Boolean,
        val emailSent: Boolean,
        val pushSent: Boolean
    )

    data class DeliveryRecord(
        val id: String,
        val eventId: String,
        val userId: String,
        val reservationId: String,
        val eventType: String,
        val createdAt: Instant,
        val emailSent: Boolean,
        val pushSent: Boolean
    )
}