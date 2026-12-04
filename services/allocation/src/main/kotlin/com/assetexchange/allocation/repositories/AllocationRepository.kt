// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/repositories/AllocationRepository.kt
package com.assetexchange.allocation.repositories

import com.assetexchange.allocation.models.Allocation
import com.assetexchange.allocation.models.AllocationStatus
import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap

@Repository
class AllocationRepository {

    private val allocations =
        ConcurrentHashMap<String, Allocation>()

    fun save(allocation: Allocation): Allocation {
        allocations[allocation.id] = allocation
        return allocation
    }

    fun findById(id: String): Allocation? {
        return allocations[id]
    }

    fun findByReservationId(
        reservationId: String
    ): Allocation? {
        return allocations.values
            .firstOrNull {
                it.reservationId == reservationId
            }
    }

    fun findByStatus(
        status: AllocationStatus
    ): List<Allocation> {
        return allocations.values
            .filter { it.status == status }
    }

    fun findAll(): List<Allocation> {
        return allocations.values.toList()
    }

    fun deleteAll() {
        allocations.clear()
    }
}