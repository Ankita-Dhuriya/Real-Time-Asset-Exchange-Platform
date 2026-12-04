package com.assetexchange.asset

import com.assetexchange.asset.models.AssetType
import com.assetexchange.asset.repositories.AssetRepository
import com.assetexchange.asset.repositories.CapacityRepository
import com.assetexchange.asset.services.AssetService
import com.assetexchange.asset.services.CapacityService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CapacityServiceTest {

    private lateinit var assetService:
        AssetService

    private lateinit var capacityService:
        CapacityService

    @BeforeEach
    fun setUp() {
        val assetRepository =
            AssetRepository()

        val capacityRepository =
            CapacityRepository()

        assetService =
            AssetService(assetRepository)

        capacityService =
            CapacityService(
                capacityRepository,
                assetService
            )
    }

    @Test
    fun `initializes capacity`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        val capacity =
            capacityService.initializeCapacity(
                asset.id,
                100
            )

        assertEquals(
            100,
            capacity.total
        )

        assertEquals(
            100,
            capacity.available
        )

        assertEquals(
            0,
            capacity.reserved
        )
    }

    @Test
    fun `reserves capacity`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        capacityService.initializeCapacity(
            asset.id,
            100
        )

        val updated =
            capacityService.reserve(
                asset.id,
                30
            )

        assertEquals(
            70,
            updated.available
        )

        assertEquals(
            30,
            updated.reserved
        )
    }

    @Test
    fun `releases capacity`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        capacityService.initializeCapacity(
            asset.id,
            100
        )

        capacityService.reserve(
            asset.id,
            40
        )

        val updated =
            capacityService.release(
                asset.id,
                15
            )

        assertEquals(
            75,
            updated.available
        )

        assertEquals(
            25,
            updated.reserved
        )
    }

    @Test
    fun `cannot reserve more than available`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        capacityService.initializeCapacity(
            asset.id,
            10
        )

        assertFailsWith<IllegalArgumentException> {
            capacityService.reserve(
                asset.id,
                11
            )
        }
    }

    @Test
    fun `capacity invariant is enforced`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        assertFailsWith<IllegalArgumentException> {
            capacityService.updateCapacity(
                assetId = asset.id,
                total = 100,
                available = 80,
                reserved = 30
            )
        }
    }

    @Test
    fun `rejects negative total capacity`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        assertFailsWith<IllegalArgumentException> {
            capacityService.initializeCapacity(
                asset.id,
                -1
            )
        }
    }

    @Test
    fun `rejects reserved exceeding total capacity`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        assertFailsWith<IllegalArgumentException> {
            capacityService.updateCapacity(
                assetId = asset.id,
                total = 50,
                available = 0,
                reserved = 60
            )
        }
    }

    @Test
    fun `rejects negative available capacity`() {
        val asset =
            assetService.createAsset(
                providerId = "provider-1",
                name = "GPU Cluster",
                type = AssetType.GPU_CLUSTER
            )

        assertFailsWith<IllegalArgumentException> {
            capacityService.updateCapacity(
                assetId = asset.id,
                total = 50,
                available = -5,
                reserved = 10
            )
        }
    }
}