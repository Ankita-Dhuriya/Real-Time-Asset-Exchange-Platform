// Kotlin implementation placeholder: services/allocation/src/test/kotlin/AllocationServiceTest.kt
package com.assetexchange.allocation

import com.assetexchange.allocation.models.AllocationStatus
import com.assetexchange.allocation.providers.MockProviderAdapter
import com.assetexchange.allocation.repositories.AllocationRepository
import com.assetexchange.allocation.services.AllocationService
import com.assetexchange.allocation.services.ResourceMatcher
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class AllocationServiceTest {

    private lateinit var repository: AllocationRepository
    private lateinit var service: AllocationService

    @BeforeEach
    fun setup() {

        repository = AllocationRepository()

        service = AllocationService(
            repository = repository,
            resourceMatcher = ResourceMatcher(),
            providerAdapter = MockProviderAdapter()
        )
    }

    @Test
    fun `should create allocation`() {

        val allocation =
            service.allocate(
                reservationId = "reservation-1",
                assetId = "asset-1",
                providerId = "provider-1",
                quantity = 2
            )

        assertEquals(
            AllocationStatus.ALLOCATED,
            allocation.status
        )

        assertEquals(
            "reservation-1",
            allocation.reservationId
        )
    }

    @Test
    fun `should return existing allocation for duplicate reservation`() {

        val first =
            service.allocate(
                reservationId = "reservation-1",
                assetId = "asset-1",
                providerId = "provider-1",
                quantity = 1
            )

        val second =
            service.allocate(
                reservationId = "reservation-1",
                assetId = "asset-1",
                providerId = "provider-1",
                quantity = 1
            )

        assertEquals(
            first.id,
            second.id
        )
    }

    @Test
    fun `should complete allocation`() {

        val allocation =
            service.allocate(
                reservationId = "reservation-1",
                assetId = "asset-1",
                providerId = "provider-1",
                quantity = 1
            )

        val completed =
            service.complete(allocation.id)

        assertEquals(
            AllocationStatus.COMPLETED,
            completed.status
        )
    }
}