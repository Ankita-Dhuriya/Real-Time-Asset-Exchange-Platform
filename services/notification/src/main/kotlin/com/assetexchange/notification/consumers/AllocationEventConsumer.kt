// Kotlin implementation placeholder: services/notification/src/main/kotlin/com/assetexchange/notification/consumers/AllocationEventConsumer.kt

package com.assetexchange.notification.consumers

import com.assetexchange.notification.services.NotificationService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component

@Component
class AllocationEventConsumer(
    private val objectMapper: ObjectMapper,
    private val notificationService: NotificationService
) {

    fun consume(payload: String): NotificationService.DeliverySummary {
        val event = objectMapper.readValue(
            payload,
            AllocationEvent::class.java
        )

        require(event.eventType.startsWith("ALLOCATION_")) {
            "Unsupported allocation event type: ${event.eventType}"
        }

        return notificationService.handle(
            NotificationService.NotificationEvent(
                eventId = event.eventId,
                eventType = event.eventType,
                userId = event.userId,
                reservationId = event.reservationId,
                assetId = event.assetId,
                message = event.message,
                email = event.email,
                pushToken = event.pushToken
            )
        )
    }

    data class AllocationEvent(
        val eventId: String,
        val eventType: String,
        val userId: String,
        val reservationId: String,
        val assetId: String? = null,
        val message: String? = null,
        val email: String? = null,
        val pushToken: String? = null
    )
}