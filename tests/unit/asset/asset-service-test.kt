// Kotlin implementation placeholder: tests/unit/asset/asset-service-test.kt
package com.assetexchange.tests.unit.asset

import com.assetexchange.asset.models.Asset
import com.assetexchange.asset.models.AssetStatus
import com.assetexchange.asset.models.AssetType
import com.assetexchange.asset.repositories.AssetRepository
import com.assetexchange.asset.services.AssetService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class AssetServiceTest {

    private lateinit var repository: InMemoryAssetRepository
    private lateinit var service: AssetService

    @BeforeEach
    fun setUp() {
        repository = InMemoryAssetRepository()
        service = AssetService(repository)
    }

    @Test
    fun `should create asset`() {
        val providerId = UUID.randomUUID()

        val asset = service.create(
            providerId = providerId,
            name = "Drone Fleet A",
            type = AssetType.DRONE,
            description = "Autonomous delivery fleet"
        )

        assertNotNull(asset.id)
        assertEquals(providerId, asset.providerId)
        assertEquals("Drone Fleet A", asset.name)
        assertEquals(AssetStatus.ACTIVE, asset.status)
    }

    @Test
    fun `should retrieve asset`() {
        val providerId = UUID.randomUUID()

        val created = service.create(
            providerId = providerId,
            name = "Satellite Alpha",
            type = AssetType.SATELLITE,
            description = "Telemetry satellite"
        )

        val result = service.getById(created.id)

        assertEquals(created.id, result.id)
        assertEquals("Satellite Alpha", result.name)
    }

    @Test
    fun `should update asset status`() {
        val asset = service.create(
            providerId = UUID.randomUUID(),
            name = "Edge Device",
            type = AssetType.EDGE_DEVICE,
            description = "Edge compute device"
        )

        val updated = service.updateStatus(
            asset.id,
            AssetStatus.MAINTENANCE
        )

        assertEquals(AssetStatus.MAINTENANCE, updated.status)
    }

    @Test
    fun `should reject blank asset name`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.create(
                providerId = UUID.randomUUID(),
                name = "",
                type = AssetType.DRONE,
                description = "Invalid asset"
            )
        }
    }

    private class InMemoryAssetRepository : AssetRepository {

        private val assets = mutableMapOf<UUID, Asset>()

        override fun save(asset: Asset): Asset {
            assets[asset.id] = asset
            return asset
        }

        override fun findById(id: UUID): Asset? {
            return assets[id]
        }

        override fun findAll(): List<Asset> {
            return assets.values.toList()
        }

        override fun findByProviderId(providerId: UUID): List<Asset> {
            return assets.values.filter { it.providerId == providerId }
        }

        override fun deleteAll() {
            assets.clear()
        }
    }
}