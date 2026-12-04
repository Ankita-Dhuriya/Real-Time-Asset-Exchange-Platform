package com.assetexchange.asset

import com.assetexchange.asset.models.AssetType
import com.assetexchange.asset.repositories.AssetRepository
import com.assetexchange.asset.repositories.AvailabilityRepository
import com.assetexchange.asset.services.AssetService
import com.assetexchange.asset.services.AvailabilityService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class AvailabilityServiceTest {

    private lateinit var assetService:
        AssetService

    private lateinit var availabilityService:
        AvailabilityService

    @BeforeEach
    fun setUp() {
        assetService =
            AssetService(
                AssetRepository()
            )

        availabilityService =
            AvailabilityService(
                AvailabilityRepository(),
                assetService
            )
    }

    @Test
    fun `adds availability window`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "Drone A",
                type = AssetType.DRONE
            )

        val start =
            Instant.parse(
                "2026-09-26T09:00:00Z"
            )

        val end =
            Instant.parse(
                "2026-09-26T18:00:00Z"
            )

        val availability =
            availabilityService.addAvailability(
                asset.id,
                start,
                end
            )

        assertEquals(
            asset.id,
            availability.assetId
        )

        assertEquals(
            start,
            availability.start
        )

        assertEquals(
            end,
            availability.end
        )
    }

    @Test
    fun `detects matching availability`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "Drone A",
                type = AssetType.DRONE
            )

        availabilityService.addAvailability(
            asset.id,
            Instant.parse(
                "2026-09-26T09:00:00Z"
            ),
            Instant.parse(
                "2026-09-26T18:00:00Z"
            )
        )

        val result =
            availabilityService.isAvailable(
                asset.id,
                Instant.parse(
                    "2026-09-26T10:00:00Z"
                ),
                Instant.parse(
                    "2026-09-26T12:00:00Z"
                )
            )

        assertTrue(result)
    }

    @Test
    fun `returns false when no availability exists`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "Drone A",
                type = AssetType.DRONE
            )

        val result =
            availabilityService.isAvailable(
                asset.id,
                Instant.parse(
                    "2026-09-26T10:00:00Z"
                ),
                Instant.parse(
                    "2026-09-26T12:00:00Z"
                )
            )

        assertFalse(result)
    }

    @Test
    fun `rejects overlapping windows`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "Drone A",
                type = AssetType.DRONE
            )

        availabilityService.addAvailability(
            asset.id,
            Instant.parse(
                "2026-09-26T09:00:00Z"
            ),
            Instant.parse(
                "2026-09-26T18:00:00Z"
            )
        )

        assertFailsWith<IllegalArgumentException> {
            availabilityService.addAvailability(
                asset.id,
                Instant.parse(
                    "2026-09-26T12:00:00Z"
                ),
                Instant.parse(
                    "2026-09-26T20:00:00Z"
                )
            )
        }
    }

    @Test
    fun `lists availability windows`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "Drone A",
                type = AssetType.DRONE
            )

        availabilityService.addAvailability(
            asset.id,
            Instant.parse(
                "2026-09-26T09:00:00Z"
            ),
            Instant.parse(
                "2026-09-26T12:00:00Z"
            )
        )

        availabilityService.addAvailability(
            asset.id,
            Instant.parse(
                "2026-09-27T09:00:00Z"
            ),
            Instant.parse(
                "2026-09-27T12:00:00Z"
            )
        )

        val windows =
            availabilityService.getAvailability(
                asset.id
            )

        assertEquals(
            2,
            windows.size
        )
    }

    @Test
    fun `rejects stale update arriving after newer update`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "Drone A",
                type = AssetType.DRONE
            )

        val initial =
            availabilityService.addAvailability(
                assetId = asset.id,
                start = Instant.parse("2026-09-26T09:00:00Z"),
                end = Instant.parse("2026-09-26T12:00:00Z"),
                updatedAt = Instant.parse("2026-09-26T08:00:00Z")
            )

        val updateB =
            availabilityService.updateAvailability(
                availabilityId = initial.id,
                start = Instant.parse("2026-09-26T10:00:00Z"),
                end = Instant.parse("2026-09-26T14:00:00Z"),
                expectedVersion = initial.version,
                updateTimestamp = Instant.parse("2026-09-26T08:05:00Z")
            )

        // Late Update A tries to overwrite with old version/timestamp
        assertFailsWith<IllegalStateException> {
            availabilityService.updateAvailability(
                availabilityId = initial.id,
                start = Instant.parse("2026-09-26T09:00:00Z"),
                end = Instant.parse("2026-09-26T13:00:00Z"),
                expectedVersion = initial.version,
                updateTimestamp = Instant.parse("2026-09-26T08:01:00Z")
            )
        }

        val current =
            availabilityService.getAvailability(asset.id).single()

        assertEquals(updateB.version, current.version)
        assertEquals(updateB.start, current.start)
        assertEquals(updateB.end, current.end)
        assertEquals(updateB.updatedAt, current.updatedAt)
    }
}
```[cite: 20, 21, 22, 23]