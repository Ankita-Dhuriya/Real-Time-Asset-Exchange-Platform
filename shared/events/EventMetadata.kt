// Kotlin implementation placeholder: shared/events/EventMetadata.kt
package com.assetexchange.shared.events

import java.time.Instant
import java.util.UUID

data class EventMetadata(
    val eventId: String = UUID.randomUUID().toString(),
    val eventType: String,
    val eventVersion: Int = 1,
    val occurredAt: Instant = Instant.now(),
    val producer: String,
    val correlationId: String,
    val causationId: String? = null,
    val tenantId: String? = null,
    val traceId: String? = null
)