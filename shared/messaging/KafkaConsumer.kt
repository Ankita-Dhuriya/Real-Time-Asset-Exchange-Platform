package com.assetexchange.shared.messaging

import com.assetexchange.shared.events.EventMetadata
import com.assetexchange.shared.logging.StructuredLogger
import com.assetexchange.shared.tracing.CorrelationId
import java.nio.charset.StandardCharsets
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class KafkaConsumer(
    private val retryPolicy: RetryPolicy = RetryPolicy(),
    private val deadLetterPublisher: DeadLetterPublisher? = null,
    private val sleeper: (Long) -> Unit = { delayMs -> Thread.sleep(delayMs) },
    private val messageHandler: (String) -> Unit = {}
) {

    private val logger =
        StructuredLogger.get(KafkaConsumer::class.java)

    /**
     * Consumes messages while preserving correlationId across initial handling,
     * every retry attempt, and any dead-letter routing.
     */
    @KafkaListener(
        topics = ["\${messaging.default-topic:asset-events}"],
        groupId = "\${spring.application.name:asset-exchange}"
    )
    fun consume(
        record: ConsumerRecord<String, String>
    ) {
        val topic = record.topic()
        val key = record.key()
        val message = record.value() ?: ""
        val correlationId = resolveCorrelationId(record, message)

        CorrelationId.withCorrelationId(correlationId) { activeCorrelationId ->
            logger.info(
                "Kafka event received",
                mapOf(
                    "topic" to topic,
                    "partition" to record.partition(),
                    "offset" to record.offset(),
                    "key" to (key ?: ""),
                    "correlationId" to activeCorrelationId,
                    "payloadSize" to message.length
                )
            )

            var attempt = 1
            while (true) {
                try {
                    processMessage(message)
                    return@withCorrelationId
                } catch (ex: NonRetryableMessageException) {
                    routeToDlqOrThrow(
                        topic = topic,
                        key = key,
                        payload = message,
                        correlationId = activeCorrelationId,
                        exception = ex,
                        attempt = attempt,
                        nonRetryable = true
                    )
                    return@withCorrelationId
                } catch (ex: Exception) {
                    if (!retryPolicy.canRetry(attempt)) {
                        routeToDlqOrThrow(
                            topic = topic,
                            key = key,
                            payload = message,
                            correlationId = activeCorrelationId,
                            exception = ex,
                            attempt = attempt,
                            nonRetryable = false
                        )
                        return@withCorrelationId
                    }

                    val delayMs = retryPolicy.delayForAttempt(attempt)
                    logger.warn(
                        "Event processing failed; scheduling retry with correlation preserved",
                        mapOf(
                            "topic" to topic,
                            "key" to (key ?: ""),
                            "correlationId" to activeCorrelationId,
                            "attempt" to attempt,
                            "maxAttempts" to retryPolicy.maxAttempts,
                            "delayMs" to delayMs,
                            "errorType" to ex.javaClass.name
                        ),
                        ex
                    )

                    try {
                        sleeper(delayMs)
                    } catch (interrupted: InterruptedException) {
                        Thread.currentThread().interrupt()
                        routeToDlqOrThrow(
                            topic = topic,
                            key = key,
                            payload = message,
                            correlationId = activeCorrelationId,
                            exception = interrupted,
                            attempt = attempt,
                            nonRetryable = false
                        )
                        return@withCorrelationId
                    }

                    attempt++
                }
            }
        }
    }

    fun consume(message: String) {
        consume(ConsumerRecord("asset-events", 0, 0L, null, message))
    }

    protected fun processMessage(message: String) {
        messageHandler(message)
    }

    private fun resolveCorrelationId(
        record: ConsumerRecord<String, String>,
        payload: String
    ): String {
        val fromHeader = EventMetadata.extractCorrelationId(record.headers())
        if (fromHeader != null) {
            return CorrelationId.normalize(fromHeader)
        }

        val fromPayload = extractCorrelationIdFromPayload(payload)
        if (fromPayload != null) {
            return CorrelationId.normalize(fromPayload)
        }

        return CorrelationId.currentOrGenerate()
    }

    private fun extractCorrelationIdFromPayload(payload: String): String? {
        val match = CORRELATION_JSON_REGEX.find(payload) ?: return null
        return match.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    private fun routeToDlqOrThrow(
        topic: String,
        key: String?,
        payload: String,
        correlationId: String,
        exception: Throwable,
        attempt: Int,
        nonRetryable: Boolean
    ) {
        val publisher = deadLetterPublisher
        if (publisher == null) {
            logger.error(
                "Retry exhausted and no DeadLetterPublisher configured; rethrowing to preserve offset semantics",
                mapOf(
                    "topic" to topic,
                    "key" to (key ?: ""),
                    "correlationId" to correlationId,
                    "attempt" to attempt,
                    "nonRetryable" to nonRetryable
                ),
                exception
            )
            if (exception is RuntimeException) throw exception
            throw IllegalStateException("Message processing failed after $attempt attempts", exception)
        }

        val published = publisher.publish(
            originalTopic = topic,
            key = key,
            payload = payload,
            exception = exception,
            attempt = attempt,
            nonRetryable = nonRetryable
        )

        if (!published) {
            logger.error(
                "Dead-letter publish failed after retry exhaustion; rethrowing so consumer container does not lose message",
                mapOf(
                    "topic" to topic,
                    "key" to (key ?: ""),
                    "correlationId" to correlationId,
                    "attempt" to attempt,
                    "nonRetryable" to nonRetryable
                ),
                exception
            )
            if (exception is RuntimeException) throw exception
            throw IllegalStateException("DLQ publish failed after $attempt attempts", exception)
        }
    }

    companion object {
        private val CORRELATION_JSON_REGEX =
            Regex("\"correlationId\"\\s*:\\s*\"([^\"]+)\"")
    }
}