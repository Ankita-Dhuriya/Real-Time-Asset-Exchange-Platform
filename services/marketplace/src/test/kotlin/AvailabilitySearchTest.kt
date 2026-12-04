// Kotlin implementation placeholder: services/marketplace/src/test/kotlin/AvailabilitySearchTest.kt

package com.assetexchange.marketplace

import com.assetexchange.marketplace.models.AssetSearchDocument
import com.assetexchange.marketplace.models.AvailabilityWindow
import com.assetexchange.marketplace.repositories.SearchRepository
import com.assetexchange.marketplace.services.AvailabilitySearchService
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AvailabilitySearchTest {

    private val repository = SearchRepository()

    private val service =
        AvailabilitySearchService(repository)

    private val windowStart =
        Instant.parse("2026-01-01T10:00:00Z")

    private val windowEnd =
        Instant.parse("2026-01-01T18:00:00Z")

    @Test
    fun `should find asset available for requested window`() {

        repository.deleteAll()

        repository.save(
            AssetSearchDocument(
                assetId = "asset-1",
                providerId = "provider-1",
                name = "Drone Alpha",
                description = "Autonomous drone",
                assetType = "DRONE",
                status = "ACTIVE",
                totalCapacity = 10,
                availableCapacity = 5,
                reservedCapacity = 5,
                availabilityWindows = listOf(
                    AvailabilityWindow(
                        start = windowStart,
                        end = windowEnd
                    )
                )
            )
        )

        val result = service.search(
            start = Instant.parse("2026-01-01T12:00:00Z"),
            end = Instant.parse("2026-01-01T14:00:00Z"),
            query = null,
            type = null,
            page = 0,
            size = 20
        )

        assertEquals(1, result.total)
        assertEquals("asset-1", result.items.first().assetId)
    }

    @Test
    fun `should not return asset without enough capacity`() {

        repository.deleteAll()

        repository.save(
            AssetSearchDocument(
                assetId = "asset-2",
                providerId = "provider-1",
                name = "Drone Beta",
                description = "Drone",
                assetType = "DRONE",
                status = "ACTIVE",
                totalCapacity = 10,
                availableCapacity = 0,
                reservedCapacity = 10,
                availabilityWindows = listOf(
                    AvailabilityWindow(
                        start = windowStart,
                        end = windowEnd
                    )
                )
            )
        )

        val result = service.search(
            start = Instant.parse("2026-01-01T12:00:00Z"),
            end = Instant.parse("2026-01-01T14:00:00Z"),
            query = null,
            type = null,
            page = 0,
            size = 20
        )

        assertEquals(0, result.total)
    }

    @Test
    fun `should not return inactive asset`() {

        repository.deleteAll()

        repository.save(
            AssetSearchDocument(
                assetId = "asset-3",
                providerId = "provider-1",
                name = "Inactive Drone",
                description = "Drone",
                assetType = "DRONE",
                status = "INACTIVE",
                totalCapacity = 10,
                availableCapacity = 10,
                reservedCapacity = 0,
                availabilityWindows = listOf(
                    AvailabilityWindow(
                        start = windowStart,
                        end = windowEnd
                    )
                )
            )
        )

        val result = service.search(
            start = Instant.parse("2026-01-01T12:00:00Z"),
            end = Instant.parse("2026-01-01T14:00:00Z"),
            query = null,
            type = null,
            page = 0,
            size = 20
        )

        assertEquals(0, result.total)
    }

    @Test
    fun `should reject invalid time range`() {

        assertFailsWith<IllegalArgumentException> {

            service.search(
                start = Instant.parse("2026-01-01T15:00:00Z"),
                end = Instant.parse("2026-01-01T12:00:00Z"),
                query = null,
                type = null,
                page = 0,
                size = 20
            )
        }
    }

    @Test
    fun `should reject zero page size`() {

        assertFailsWith<IllegalArgumentException> {

            service.search(
                start = Instant.parse("2026-01-01T12:00:00Z"),
                end = Instant.parse("2026-01-01T14:00:00Z"),
                query = null,
                type = null,
                page = 0,
                size = 0
            )
        }
    }
}