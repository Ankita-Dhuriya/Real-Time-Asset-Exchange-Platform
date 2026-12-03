package com.assetexchange.shared.messaging

import com.assetexchange.shared.events.DomainEvent
import com.assetexchange.shared.events.EventMetadata
import com.assetexchange.shared.events.EventSerializer
import com.assetexchange.shared.tracing.CorrelationId
import java.nio.charset.StandardCharsets
import org.apache.kafka.clients.producer.ProducerRecord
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
        val correlationId = CorrelationId.normalize(
            event.metadata.correlationId.takeIf { it.isNotBlank() } ?: CorrelationId.current()
        )
        val metadata = event.metadata.copy(correlationId = correlationId)
        val enrichedEvent = event.copy(metadata = metadata)
        val serializedEvent = eventSerializer.serialize(enrichedEvent)

        val record = ProducerRecord(topic, key, serializedEvent).apply {
            headers().add(
                CorrelationId.HEADER_NAME,
                correlationId.toByteArray(StandardCharsets.UTF_8)
            )
            headers().add(
                EventMetadata.RETRY_ATTEMPT_HEADER,
                metadata.attempt.toString().toByteArray(StandardCharsets.UTF_8)
            )
            metadata.causationId?.let { causation ->
                headers().add(
                    EventMetadata.CAUSATION_ID_HEADER,
                    causation.toByteArray(StandardCharsets.UTF_8)
                )
            }
            metadata.traceId?.let { trace ->
                headers().add(
                    EventMetadata.TRACE_ID_HEADER,
                    trace.toByteArray(StandardCharsets.UTF_8)
                )
            }
            metadata.tenantId?.let { tenant ->
                headers().add(
                    EventMetadata.TENANT_ID_HEADER,
                    tenant.toByteArray(StandardCharsets.UTF_8)
                )
            }
        }

        CorrelationId.withCorrelationId(correlationId) {
            kafkaTemplate.send(record)
        }
    }

    fun publishRaw(
        topic: String,
        key: String,
        payload: String,
        correlationId: String? = null
    ) {
        val resolvedCorrelationId = CorrelationId.normalize(
            correlationId ?: CorrelationId.current()
        )
        val record = ProducerRecord(topic, key, payload).apply {
            headers().add(
                CorrelationId.HEADER_NAME,
                resolvedCorrelationId.toByteArray(StandardCharsets.UTF_8)
            )
        }

        CorrelationId.withCorrelationId(resolvedCorrelationId) {
            kafkaTemplate.send(record)
        }
    }
}