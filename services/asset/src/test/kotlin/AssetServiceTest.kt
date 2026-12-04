// Kotlin implementation placeholder: services/asset/src/test/kotlin/AssetServiceTest.kt

package com.assetexchange.asset

import com.assetexchange.asset.models.AssetStatus
import com.assetexchange.asset.models.AssetType
import com.assetexchange.asset.repositories.AssetRepository
import com.assetexchange.asset.services.AssetService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AssetServiceTest {

    private lateinit var repository:
        AssetRepository

    private lateinit var service:
        AssetService

    @BeforeEach
    fun setUp() {
        repository = AssetRepository()
        service = AssetService(repository)
    }

    @Test
    fun `creates asset`() {
        val asset = service.createAsset(
            providerId = "provider-1",
            name = "Drone Fleet A",
            type = AssetType.DRONE,
            description = "Autonomous drone fleet"
        )

        assertEquals(
            "provider-1",
            asset.providerId
        )

        assertEquals(
            "Drone Fleet A",
            asset.name
        )

        assertEquals(
            AssetType.DRONE,
            asset.type
        )

        assertEquals(
            AssetStatus.ACTIVE,
            asset.status
        )
    }

    @Test
    fun `finds asset`() {
        val created = service.createAsset(
            providerId = "provider-1",
            name = "GPU Cluster",
            type = AssetType.GPU_CLUSTER
        )

        val found =
            service.getAsset(created.id)

        assertEquals(
            created.id,
            found.id
        )
    }

    @Test
    fun `lists provider assets`() {
        service.createAsset(
            providerId = "provider-1",
            name = "Asset A",
            type = AssetType.DRONE
        )

        service.createAsset(
            providerId = "provider-1",
            name = "Asset B",
            type = AssetType.VEHICLE
        )

        service.createAsset(
            providerId = "provider-2",
            name = "Asset C",
            type = AssetType.SENSOR
        )

        val assets =
            service.listProviderAssets(
                "provider-1"
            )

        assertEquals(
            2,
            assets.size
        )
    }

    @Test
    fun `updates asset status`() {
        val asset = service.createAsset(
            providerId = "provider-1",
            name = "Sensor A",
            type = AssetType.SENSOR
        )

        val updated =
            service.updateStatus(
                asset.id,
                AssetStatus.MAINTENANCE
            )

        assertEquals(
            AssetStatus.MAINTENANCE,
            updated.status
        )
    }

    @Test
    fun `missing asset throws exception`() {
        assertFailsWith<NoSuchElementException> {
            service.getAsset(
                java.util.UUID.randomUUID()
            )
        }
    }
}