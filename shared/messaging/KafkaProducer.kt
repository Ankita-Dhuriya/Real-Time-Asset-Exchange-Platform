// Kotlin implementation placeholder: shared/messaging/KafkaProducer.kt
package com.assetexchange.shared.messaging

import com.assetexchange.shared.events.DomainEvent
import com.assetexchange.shared.events.EventSerializer
import org.springframework.kafka.core.KafkaTemplate

class KafkaProducer(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val eventSerializer: EventSerializer
) {

    fun <T> publish(
        topic: String,
        key: String,
        event: DomainEvent<T>
    ) {
        val serializedEvent =
            eventSerializer.serialize(event)

        kafkaTemplate.send(
            topic,
            key,
            serializedEvent
        )
    }

    fun publishRaw(
        topic: String,
        key: String,
        payload: String
    ) {
        kafkaTemplate.send(
            topic,
            key,
            payload
        )
    }
}