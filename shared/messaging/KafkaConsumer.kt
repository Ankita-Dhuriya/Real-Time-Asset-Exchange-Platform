package com.assetexchange.shared.messaging

import com.assetexchange.shared.logging.StructuredLogger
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
     * Consumes messages with bounded retry and dead-letter routing on exhaustion
     * so failed events are never silently dropped.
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

        logger.info(
            "Kafka event received",
            mapOf(
                "topic" to topic,
                "partition" to record.partition(),
                "offset" to record.offset(),
                "key" to (key ?: ""),
                "payloadSize" to message.length
            )
        )

        var attempt = 1
        while (true) {
            try {
                processMessage(message)
                return
            } catch (ex: NonRetryableMessageException) {
                routeToDlqOrThrow(
                    topic = topic,
                    key = key,
                    payload = message,
                    exception = ex,
                    attempt = attempt,
                    nonRetryable = true
                )
                return
            } catch (ex: Exception) {
                if (!retryPolicy.canRetry(attempt)) {
                    routeToDlqOrThrow(
                        topic = topic,
                        key = key,
                        payload = message,
                        exception = ex,
                        attempt = attempt,
                        nonRetryable = false
                    )
                    return
                }

                val delayMs = retryPolicy.delayForAttempt(attempt)
                logger.warn(
                    "Event processing failed; scheduling retry",
                    mapOf(
                        "topic" to topic,
                        "key" to (key ?: ""),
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
                        exception = interrupted,
                        attempt = attempt,
                        nonRetryable = false
                    )
                    return
                }

                attempt++
            }
        }
    }

    fun consume(message: String) {
        consume(ConsumerRecord("asset-events", 0, 0L, null, message))
    }

    protected fun processMessage(message: String) {
        messageHandler(message)
    }

    private fun routeToDlqOrThrow(
        topic: String,
        key: String?,
        payload: String,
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
                    "attempt" to attempt,
                    "nonRetryable" to nonRetryable
                ),
                exception
            )
            if (exception is RuntimeException) throw exception
            throw IllegalStateException("DLQ publish failed after $attempt attempts", exception)
        }
    }
}

class NonRetryableMessageException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)