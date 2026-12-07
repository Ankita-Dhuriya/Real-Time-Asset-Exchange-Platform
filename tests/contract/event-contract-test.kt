// Kotlin implementation placeholder: tests/contract/event-contract-test.kt
package com.assetexchange.tests.contract

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class EventContractTest {

    private val mapper = ObjectMapper()

    private val eventDirectory =
        File("events/schemas")

    @Test
    fun `event schemas should contain standard envelope fields`() {
        val schemaFiles =
            eventDirectory
                .walkTopDown()
                .filter {
                    it.isFile &&
                    it.extension == "json"
                }
                .toList()

        assertTrue(schemaFiles.isNotEmpty())

        schemaFiles.forEach { file ->
            val schema =
                mapper.readTree(file)

            val properties =
                schema["properties"]

            assertNotNull(properties)

            assertNotNull(properties["eventId"])
            assertNotNull(properties["eventType"])
            assertNotNull(properties["eventVersion"])
            assertNotNull(properties["occurredAt"])
            assertNotNull(properties["producer"])
            assertNotNull(properties["payload"])
        }
    }

    @Test
    fun `event examples should have event id and type`() {
        val examplesDirectory =
            File("events/examples")

        examplesDirectory
            .walkTopDown()
            .filter {
                it.isFile &&
                it.extension == "json"
            }
            .forEach { file ->

                val event: JsonNode =
                    mapper.readTree(file)

                assertTrue(
                    event.hasNonNull("eventId"),
                    "Missing eventId in ${file.name}"
                )

                assertTrue(
                    event.hasNonNull("eventType"),
                    "Missing eventType in ${file.name}"
                )
            }
    }
}