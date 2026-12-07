package com.assetexchange.shared.logging

import java.util.concurrent.TimeUnit
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class StructuredLogger(
    private val logger: Logger
) {

    fun info(
        message: String,
        fields: Map<String, Any?> = emptyMap()
    ) {
        logger.info(format(message, fields))
    }

    fun warn(
        message: String,
        fields: Map<String, Any?> = emptyMap()
    ) {
        logger.warn(format(message, fields))
    }

    fun error(
        message: String,
        fields: Map<String, Any?> = emptyMap(),
        throwable: Throwable? = null
    ) {
        if (throwable != null) {
            logger.error(format(message, fields), throwable)
        } else {
            logger.error(format(message, fields))
        }
    }

    fun debug(
        message: String,
        fields: Map<String, Any?> = emptyMap()
    ) {
        logger.debug(format(message, fields))
    }

    fun latency(
        message: String,
        operation: String,
        elapsedNanos: Long,
        extraFields: Map<String, Any?> = emptyMap()
    ) {
        val safeNanos = elapsedNanos.coerceAtLeast(0L)
        val latencyMs = safeNanos / 1_000_000.0
        val latencySeconds = safeNanos.toDouble() / TimeUnit.SECONDS.toNanos(1).toDouble()

        info(
            message,
            extraFields + mapOf(
                "operation" to operation,
                "latencyMs" to String.format(java.util.Locale.ROOT, "%.3f", latencyMs),
                "latencySeconds" to String.format(java.util.Locale.ROOT, "%.6f", latencySeconds)
            )
        )
    }

    private fun format(
        message: String,
        fields: Map<String, Any?>
    ): String {
        if (fields.isEmpty()) {
            return message
        }

        val structuredFields = fields.entries
            .joinToString(" ") { (key, value) ->
                "$key=${sanitize(value)}"
            }

        return "$message $structuredFields"
    }

    private fun sanitize(value: Any?): String =
        value?.toString()
            ?.replace("\n", " ")
            ?.replace("\r", " ")
            ?: "null"

    companion object {
        fun get(clazz: Class<*>): StructuredLogger =
            StructuredLogger(
                LoggerFactory.getLogger(clazz)
            )
    }
}