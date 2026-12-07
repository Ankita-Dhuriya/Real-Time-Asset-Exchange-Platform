// Kotlin implementation placeholder: tests/integration/reservation-flow-test.kt
package com.assetexchange.tests.integration

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.net.HttpURLConnection
import java.net.URI
import java.time.Instant

class ReservationFlowIntegrationTest {

    private val baseUrl =
        System.getenv("RESERVATION_URL")
            ?: "http://localhost:8084"

    @Test
    fun `reservation API should accept valid reservation`() {
        val connection = URI.create(
            "$baseUrl/api/reservations"
        ).toURL().openConnection() as HttpURLConnection

        connection.requestMethod = "POST"
        connection.setRequestProperty(
            "Content-Type",
            "application/json"
        )
        connection.doOutput = true

        val payload = """
            {
              "userId": "00000000-0000-0000-0000-000000000001",
              "assetId": "00000000-0000-0000-0000-000000000002",
              "quantity": 1,
              "start": "${Instant.now().plusSeconds(3600)}",
              "end": "${Instant.now().plusSeconds(7200)}"
            }
        """.trimIndent()

        connection.outputStream.use {
            it.write(payload.toByteArray())
        }

        val status = connection.responseCode

        assertTrue(
            status == 200 ||
            status == 201 ||
            status == 202
        )

        connection.disconnect()
    }

    @Test
    fun `invalid reservation should return client error`() {
        val connection = URI.create(
            "$baseUrl/api/reservations"
        ).toURL().openConnection() as HttpURLConnection

        connection.requestMethod = "POST"
        connection.setRequestProperty(
            "Content-Type",
            "application/json"
        )
        connection.doOutput = true

        connection.outputStream.use {
            it.write(
                """{"quantity":0}""".toByteArray()
            )
        }

        assertTrue(
            connection.responseCode in 400..499
        )

        connection.disconnect()
    }
}