// Kotlin implementation placeholder: shared/tracing/CorrelationId.kt
package com.assetexchange.shared.tracing

import java.util.UUID

object CorrelationId {

    const val HEADER_NAME = "X-Correlation-ID"

    fun generate(): String =
        UUID.randomUUID().toString()

    fun normalize(value: String?): String =
        value?.takeIf { it.isNotBlank() }
            ?: generate()
}