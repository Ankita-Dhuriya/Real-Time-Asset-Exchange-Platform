package com.assetexchange.shared.tracing

import java.util.UUID
import org.slf4j.MDC

object CorrelationId {

    const val HEADER_NAME = "X-Correlation-ID"
    const val MDC_KEY = "correlationId"

    private val currentCorrelationId = ThreadLocal<String?>()

    fun generate(): String =
        UUID.randomUUID().toString()

    fun normalize(value: String?): String =
        value?.trim()?.takeIf { it.isNotEmpty() }
            ?: generate()

    fun current(): String? =
        currentCorrelationId.get()
            ?: MDC.get(MDC_KEY)?.takeIf { it.isNotBlank() }

    fun currentOrGenerate(): String =
        current() ?: generate()

    fun set(correlationId: String?): String {
        val normalized = normalize(correlationId)
        currentCorrelationId.set(normalized)
        MDC.put(MDC_KEY, normalized)
        return normalized
    }

    fun clear() {
        currentCorrelationId.remove()
        MDC.remove(MDC_KEY)
    }

    inline fun <T> withCorrelationId(
        correlationId: String?,
        block: (String) -> T
    ): T {
        val previous = currentCorrelationId.get()
        val previousMdc = MDC.get(MDC_KEY)
        val normalized = normalize(correlationId)
        currentCorrelationId.set(normalized)
        MDC.put(MDC_KEY, normalized)
        return try {
            block(normalized)
        } finally {
            if (previous != null) {
                currentCorrelationId.set(previous)
            } else {
                currentCorrelationId.remove()
            }
            if (previousMdc != null) {
                MDC.put(MDC_KEY, previousMdc)
            } else {
                MDC.remove(MDC_KEY)
            }
        }
    }
}