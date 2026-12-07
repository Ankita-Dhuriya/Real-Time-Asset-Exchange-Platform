// Kotlin implementation placeholder: services/notification/src/main/kotlin/com/assetexchange/notification/consumers/ReservationEventConsumer.kt

package com.assetexchange.notification.consumers

import com.assetexchange.notification.services.NotificationService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component

@Component
class ReservationEventConsumer(
    private val objectMapper: ObjectMapper,
    private val notificationService: NotificationService
) {

    fun consume(payload: String): NotificationService.DeliverySummary {
        val event = objectMapper.readValue(
            payload,
            NotificationEvent::class.java
        )

        require(event.eventType.startsWith("RESERVATION_")) {
            "Unsupported reservation event type: ${event.eventType}"
        }

        return notificationService.handle(
            event.toNotificationEvent()
        )
    }

    data class NotificationEvent(
        val eventId: String,
        val eventType: String,
        val userId: String,
        val reservationId: String,
        val assetId: String? = null,
        val message: String? = null,
        val email: String? = null,
        val pushToken: String? = null
    ) {

        fun toNotificationEvent() =
            NotificationService.NotificationEvent(
                eventId = eventId,
                eventType = eventType,
                userId = userId,
                reservationId = reservationId,
                assetId = assetId,
                message = message,
                email = email,
                pushToken = pushToken
            )
    }
}