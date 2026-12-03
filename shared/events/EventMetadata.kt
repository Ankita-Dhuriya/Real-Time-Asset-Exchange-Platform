package com.assetexchange.shared.events

import com.assetexchange.shared.tracing.CorrelationId
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.UUID
import org.apache.kafka.common.header.Headers

data class EventMetadata(
    val eventId: String = UUID.randomUUID().toString(),
    val eventType: String,
    val eventVersion: Int = 1,
    val occurredAt: Instant = Instant.now(),
    val producer: String,
    val correlationId: String,
    val causationId: String? = null,
    val tenantId: String? = null,
    val traceId: String? = null,
    val attempt: Int = 1
) {

    fun withRetryAttempt(nextAttempt: Int, newCausationId: String? = eventId): EventMetadata {
        require(nextAttempt >= 1) { "attempt must be >= 1, got $nextAttempt" }
        return copy(
            attempt = nextAttempt,
            causationId = newCausationId ?: causationId
        )
    }

    fun withNormalizedCorrelationId(): EventMetadata =
        copy(correlationId = CorrelationId.normalize(correlationId))

    companion object {
        const val CORRELATION_ID_HEADER = CorrelationId.HEADER_NAME
        const val CAUSATION_ID_HEADER = "X-Causation-ID"
        const val TRACE_ID_HEADER = "X-Trace-ID"
        const val TENANT_ID_HEADER = "X-Tenant-ID"
        const val RETRY_ATTEMPT_HEADER = "X-Retry-Attempt"

        fun extractCorrelationId(headers: Headers?): String? {
            if (headers == null) return null
            val direct = headers.lastHeader(CORRELATION_ID_HEADER)
                ?: headers.lastHeader(CORRELATION_ID_HEADER.lowercase())
            return direct?.value()
                ?.toString(StandardCharsets.UTF_8)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        }

        fun extractHeaderValue(headers: Headers?, name: String): String? {
            if (headers == null) return null
            val header = headers.lastHeader(name) ?: headers.lastHeader(name.lowercase())
            return header?.value()
                ?.toString(StandardCharsets.UTF_8)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        }
    }
}