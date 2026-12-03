// Kotlin implementation placeholder: shared/messaging/DeadLetterPublisher.kt
package com.assetexchange.shared.messaging

import com.assetexchange.shared.logging.StructuredLogger
import org.springframework.kafka.core.KafkaTemplate

class DeadLetterPublisher(
    private val kafkaTemplate: KafkaTemplate<String, String>
) {

    private val logger =
        StructuredLogger.get(DeadLetterPublisher::class.java)

    fun publish(
        originalTopic: String,
        key: String,
        payload: String,
        exception: Throwable?,
        attempt: Int
    ) {
        val dlqTopic = "$originalTopic.DLT"

        logger.error(
            "Publishing event to dead-letter topic",
            mapOf(
                "topic" to originalTopic,
                "dlqTopic" to dlqTopic,
                "key" to key,
                "attempt" to attempt,
                "errorType" to exception?.javaClass?.simpleName
            ),
            exception
        )

        kafkaTemplate.send(
            dlqTopic,
            key,
            payload
        )
    }
}