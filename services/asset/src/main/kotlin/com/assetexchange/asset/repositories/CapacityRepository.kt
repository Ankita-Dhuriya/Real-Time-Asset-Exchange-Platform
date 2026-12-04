// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/repositories/CapacityRepository.kt

package com.assetexchange.asset.repositories

import com.assetexchange.asset.models.Capacity
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class CapacityRepository {

    private val capacities =
        ConcurrentHashMap<UUID, Capacity>()

    fun save(capacity: Capacity): Capacity {
        capacities[capacity.assetId] = capacity
        return capacity
    }

    fun findByAssetId(
        assetId: UUID
    ): Capacity? {
        return capacities[assetId]
    }

    fun deleteAll() {
        capacities.clear()
    }
}