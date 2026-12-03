// Kotlin implementation placeholder: shared/events/EventSerializer.kt
package com.assetexchange.shared.events

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule

class EventSerializer(
    private val objectMapper: ObjectMapper
) {

    fun <T> serialize(
        event: DomainEvent<T>
    ): String =
        objectMapper.writeValueAsString(event)

    fun <T> deserialize(
        json: String,
        type: Class<T>
    ): T =
        objectMapper.readValue(json, type)

    fun serializePayload(
        payload: Any
    ): String =
        objectMapper.writeValueAsString(payload)

    fun <T> deserializePayload(
        json: String,
        type: Class<T>
    ): T =
        objectMapper.readValue(json, type)

    companion object {
        fun default(): EventSerializer =
            EventSerializer(
                ObjectMapper().registerKotlinModule()
            )
    }
}