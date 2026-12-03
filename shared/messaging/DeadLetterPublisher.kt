package com.assetexchange.shared.messaging

import com.assetexchange.shared.logging.StructuredLogger
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.concurrent.TimeUnit
import org.apache.kafka.clients.producer.ProducerRecord
import org.springframework.kafka.core.KafkaTemplate

class DeadLetterPublisher(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val sendTimeoutMs: Long = 5_000
) {

    private val logger =
        StructuredLogger.get(DeadLetterPublisher::class.java)

    init {
        require(sendTimeoutMs > 0) { "sendTimeoutMs must be > 0" }
    }

    /**
     * Publishes an exhausted or non-retryable message to `<originalTopic>.DLT` with
     * diagnostic metadata headers. Returns true if persisted to the DLQ topic, or false
     * if DLQ publication itself failed after logging full context so the payload is not lost.
     */
    fun publish(
        originalTopic: String,
        key: String?,
        payload: String,
        exception: Throwable?,
        attempt: Int,
        nonRetryable: Boolean = false
    ): Boolean {
        val dlqTopic = "$originalTopic.DLT"
        val errorType = exception?.javaClass?.name ?: "UnknownError"
        val errorMessage = exception?.message?.take(512) ?: "No error message"

        val record = ProducerRecord(dlqTopic, key, payload).apply {
            headers().add("x-dlq-original-topic", originalTopic.toByteArray(StandardCharsets.UTF_8))
            headers().add("x-dlq-attempt", attempt.toString().toByteArray(StandardCharsets.UTF_8))
            headers().add("x-dlq-non-retryable", nonRetryable.toString().toByteArray(StandardCharsets.UTF_8))
            headers().add("x-dlq-error-type", errorType.toByteArray(StandardCharsets.UTF_8))
            headers().add("x-dlq-error-message", errorMessage.toByteArray(StandardCharsets.UTF_8))
            headers().add("x-dlq-timestamp", Instant.now().toString().toByteArray(StandardCharsets.UTF_8))
            if (key != null) {
                headers().add("x-dlq-original-key", key.toByteArray(StandardCharsets.UTF_8))
            }
        }

        return try {
            kafkaTemplate.send(record).get(sendTimeoutMs, TimeUnit.MILLISECONDS)
            logger.error(
                "Published event to dead-letter topic",
                mapOf(
                    "topic" to originalTopic,
                    "dlqTopic" to dlqTopic,
                    "key" to (key ?: ""),
                    "attempt" to attempt,
                    "nonRetryable" to nonRetryable,
                    "errorType" to errorType
                ),
                exception
            )
            true
        } catch (dlqError: Exception) {
            logger.error(
                "CRITICAL: Failed to publish event to dead-letter topic; preserving payload in error log",
                mapOf(
                    "topic" to originalTopic,
                    "dlqTopic" to dlqTopic,
                    "key" to (key ?: ""),
                    "attempt" to attempt,
                    "nonRetryable" to nonRetryable,
                    "originalErrorType" to errorType,
                    "dlqErrorType" to dlqError.javaClass.name,
                    "payload" to payload
                ),
                dlqError
            )
            false
        }
    }
}