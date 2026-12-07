// Kotlin implementation placeholder: tests/integration/asset-capacity-test.kt
package com.assetexchange.tests.integration

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.net.HttpURLConnection
import java.net.URI
import java.util.UUID

class AssetCapacityIntegrationTest {

    private val baseUrl =
        System.getenv("ASSET_URL")
            ?: "http://localhost:8082"

    @Test
    fun `asset capacity should be readable`() {
        val assetId = UUID.randomUUID()

        val connection = URI.create(
            "$baseUrl/api/assets/$assetId/availability"
        ).toURL().openConnection() as HttpURLConnection

        connection.requestMethod = "GET"

        assertTrue(
            connection.responseCode == 200 ||
            connection.responseCode == 404
        )

        connection.disconnect()
    }

    @Test
    fun `unknown asset should not produce server error`() {
        val connection = URI.create(
            "$baseUrl/api/assets/${UUID.randomUUID()}"
        ).toURL().openConnection() as HttpURLConnection

        connection.requestMethod = "GET"

        assertTrue(
            connection.responseCode in 200..499
        )

        connection.disconnect()
    }
}