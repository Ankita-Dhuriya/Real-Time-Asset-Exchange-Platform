// Kotlin implementation placeholder: tests/unit/allocation/allocation-service-test.kt
package com.assetexchange.tests.unit.allocation

import com.assetexchange.allocation.models.AllocationStatus
import com.assetexchange.allocation.repositories.AllocationRepository
import com.assetexchange.allocation.services.AllocationService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.UUID

class AllocationServiceTest {

    @Test
    fun `allocation should create provider allocation`() {
        val repository = FakeAllocationRepository()
        val service = AllocationService(
            repository = repository,
            resourceMatcher = FakeResourceMatcher(),
            providerAdapter = FakeProviderAdapter()
        )

        val allocation = service.allocate(
            reservationId = UUID.randomUUID(),
            assetId = UUID.randomUUID(),
            providerId = UUID.randomUUID(),
            quantity = 2
        )

        assertNotNull(allocation.id)
        assertEquals(2, allocation.quantity)
        assertEquals(
            AllocationStatus.ALLOCATED,
            allocation.status
        )
        assertNotNull(allocation.providerReference)
    }

    @Test
    fun `duplicate reservation should be idempotent`() {
        val repository = FakeAllocationRepository()

        val service = AllocationService(
            repository = repository,
            resourceMatcher = FakeResourceMatcher(),
            providerAdapter = FakeProviderAdapter()
        )

        val reservationId = UUID.randomUUID()

        val first = service.allocate(
            reservationId,
            UUID.randomUUID(),
            UUID.randomUUID(),
            1
        )

        val second = service.allocate(
            reservationId,
            UUID.randomUUID(),
            UUID.randomUUID(),
            1
        )

        assertEquals(first.id, second.id)
        assertEquals(1, repository.allocations.size)
    }

    @Test
    fun `allocation should be completed`() {
        val repository = FakeAllocationRepository()

        val service = AllocationService(
            repository = repository,
            resourceMatcher = FakeResourceMatcher(),
            providerAdapter = FakeProviderAdapter()
        )

        val allocation = service.allocate(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            1
        )

        val completed = service.complete(allocation.id)

        assertEquals(
            AllocationStatus.COMPLETED,
            completed.status
        )
    }

    private class FakeAllocationRepository :
        AllocationRepository {

        val allocations = mutableMapOf<UUID, Any>()

        override fun findByReservationId(reservationId: UUID): Any? = null

        override fun findById(id: UUID): Any? = null
    }

    private class FakeResourceMatcher {
        fun match(
            providerId: UUID,
            assetId: UUID
        ): String = "$providerId:$assetId"
    }

    private class FakeProviderAdapter
}