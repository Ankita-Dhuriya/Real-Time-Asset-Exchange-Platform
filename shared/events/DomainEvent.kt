// Kotlin implementation placeholder: shared/events/DomainEvent.kt
package com.assetexchange.shared.events

interface DomainEvent<T> {

    val eventId: String
    val eventType: String
    val eventVersion: Int
    val occurredAt: String
    val producer: String
    val correlationId: String
    val causationId: String?
    val payload: T
}