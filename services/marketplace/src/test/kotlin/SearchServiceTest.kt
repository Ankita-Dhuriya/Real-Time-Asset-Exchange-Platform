// Kotlin implementation placeholder: services/marketplace/src/test/kotlin/SearchServiceTest.kt

package com.assetexchange.marketplace

import com.assetexchange.marketplace.models.AssetSearchDocument
import com.assetexchange.marketplace.repositories.SearchRepository
import com.assetexchange.marketplace.services.SearchService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchServiceTest {

    private lateinit var repository: SearchRepository
    private lateinit var service: SearchService

    @BeforeEach
    fun setup() {
        repository = SearchRepository()
        service = SearchService(repository)

        repository.save(
            AssetSearchDocument(
                assetId = "asset-1",
                providerId = "provider-1",
                name = "Industrial Drone",
                description = "Long range autonomous drone",
                assetType = "DRONE",
                status = "ACTIVE",
                totalCapacity = 10,
                availableCapacity = 8,
                reservedCapacity = 2,
                availabilityWindows = emptyList(),
                indexedAt = Instant.parse("2026-01-01T00:00:00Z")
            )
        )

        repository.save(
            AssetSearchDocument(
                assetId = "asset-2",
                providerId = "provider-2",
                name = "Satellite",
                description = "Low earth orbit satellite",
                assetType = "SATELLITE",
                status = "ACTIVE",
                totalCapacity = 5,
                availableCapacity = 5,
                reservedCapacity = 0,
                availabilityWindows = emptyList(),
                indexedAt = Instant.parse("2026-01-02T00:00:00Z")
            )
        )
    }

    @Test
    fun `should search by text`() {
        val result = service.search(
            query = "drone",
            providerId = null,
            type = null,
            status = null,
            page = 0,
            size = 20
        )

        assertEquals(1, result.total)
        assertEquals("asset-1", result.items.first().assetId)
    }

    @Test
    fun `should filter by provider`() {
        val result = service.search(
            query = null,
            providerId = "provider-2",
            type = null,
            status = null,
            page = 0,
            size = 20
        )

        assertEquals(1, result.total)
        assertEquals("asset-2", result.items.first().assetId)
    }

    @Test
    fun `should filter by type`() {
        val result = service.search(
            query = null,
            providerId = null,
            type = "DRONE",
            status = null,
            page = 0,
            size = 20
        )

        assertEquals(1, result.total)
        assertEquals("DRONE", result.items.first().assetType)
    }

    @Test
    fun `should filter by status`() {
        val result = service.search(
            query = null,
            providerId = null,
            type = null,
            status = "ACTIVE",
            page = 0,
            size = 20
        )

        assertEquals(2, result.total)
        assertTrue(result.items.all { it.status == "ACTIVE" })
    }

    @Test
    fun `should paginate results`() {

        val result = service.search(
            query = null,
            providerId = null,
            type = null,
            status = null,
            page = 0,
            size = 1
        )

        assertEquals(2, result.total)
        assertEquals(1, result.items.size)
    }

    @Test
    fun `should reject invalid page`() {

        kotlin.test.assertFailsWith<IllegalArgumentException> {
            service.search(
                query = null,
                providerId = null,
                type = null,
                status = null,
                page = -1,
                size = 20
            )
        }
    }

    @Test
    fun `should reject invalid size`() {

        kotlin.test.assertFailsWith<IllegalArgumentException> {
            service.search(
                query = null,
                providerId = null,
                type = null,
                status = null,
                page = 0,
                size = 101
            )
        }
    }
}