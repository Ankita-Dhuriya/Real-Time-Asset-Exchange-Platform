// Kotlin implementation placeholder: shared/logging/StructuredLogger.kt
package com.assetexchange.shared.logging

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