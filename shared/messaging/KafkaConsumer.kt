// Kotlin implementation placeholder: shared/messaging/KafkaConsumer.kt
package com.assetexchange.shared.messaging

import com.assetexchange.shared.logging.StructuredLogger
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class KafkaConsumer {

    private val logger =
        StructuredLogger.get(KafkaConsumer::class.java)

    /**
     * Generic listener boundary.
     *
     * Individual services should normally define typed consumers
     * for their own domain events.
     */
    @KafkaListener(
        topics = ["\${messaging.default-topic:asset-events}"],
        groupId = "\${spring.application.name:asset-exchange}"
    )
    fun consume(
        message: String
    ) {
        logger.info(
            "Kafka event received",
            mapOf(
                "payloadSize" to message.length
            )
        )

        /*
         * Domain-specific processing belongs in the consuming service.
         *
         * Example:
         *
         * reservationEventConsumer.handle(message)
         */
    }
}