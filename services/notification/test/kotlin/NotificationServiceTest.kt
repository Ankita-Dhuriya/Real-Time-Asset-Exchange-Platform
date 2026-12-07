// Kotlin implementation placeholder: services/notification/src/test/kotlin/NotificationServiceTest.kt
package com.assetexchange.notification

import com.assetexchange.notification.config.NotificationConfig
import com.assetexchange.notification.senders.EmailSender
import com.assetexchange.notification.senders.PushNotificationSender
import com.assetexchange.notification.services.NotificationService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationServiceTest {

    private val config = NotificationConfig()

    private val service =
        NotificationService(
            emailSender = EmailSender(),
            pushSender = PushNotificationSender(),
            config = config
        )

    @Test
    fun `sends enabled channels`() {

        val result =
            service.handle(
                NotificationService.NotificationEvent(
                    eventId = "event-1",
                    eventType = "RESERVATION_CONFIRMED",
                    userId = "user-1",
                    reservationId = "reservation-1",
                    email = "user@example.com",
                    pushToken = "push-token"
                )
            )

        assertTrue(result.emailSent)
        assertTrue(result.pushSent)
        assertFalse(result.duplicate)
    }

    @Test
    fun `duplicate event is idempotent`() {

        val event =
            NotificationService.NotificationEvent(
                eventId = "event-2",
                eventType = "ALLOCATION_COMPLETED",
                userId = "user-1",
                reservationId = "reservation-2",
                email = "user@example.com"
            )

        val first = service.handle(event)
        val second = service.handle(event)

        assertFalse(first.duplicate)
        assertTrue(second.duplicate)
        assertEquals(
            1,
            service.processedEventCount()
        )
    }

    @Test
    fun `channels can be disabled`() {

        config.emailEnabled = false
        config.pushEnabled = false

        val result =
            service.handle(
                NotificationService.NotificationEvent(
                    eventId = "event-3",
                    eventType = "RESERVATION_CANCELLED",
                    userId = "user-1",
                    reservationId = "reservation-3",
                    email = "user@example.com",
                    pushToken = "push-token"
                )
            )

        assertFalse(result.emailSent)
        assertFalse(result.pushSent)
    }
}