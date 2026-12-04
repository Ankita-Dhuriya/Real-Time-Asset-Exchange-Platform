// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/providers/MockProviderAdapter.kt
package com.assetexchange.allocation.providers

import org.springframework.stereotype.Component
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Component
class MockProviderAdapter : ProviderAdapter {

    private val allocations =
        ConcurrentHashMap<String, ProviderAllocationState>()

    override fun allocate(
        providerId: String,
        resourceId: String,
        quantity: Int
    ): ProviderAllocationResult {

        require(providerId.isNotBlank())
        require(resourceId.isNotBlank())
        require(quantity > 0)

        val reference =
            "mock-${UUID.randomUUID()}"

        allocations[
            reference
        ] = ProviderAllocationState.ALLOCATED

        return ProviderAllocationResult(
            providerReference = reference
        )
    }

    override fun getAllocationStatus(
        providerId: String,
        providerReference: String
    ): ProviderAllocationState {

        return allocations[
            providerReference
        ] ?: ProviderAllocationState.UNKNOWN
    }

    fun markCompleted(
        providerReference: String
    ) {
        allocations[
            providerReference
        ] = ProviderAllocationState.COMPLETED
    }

    fun markFailed(
        providerReference: String
    ) {
        allocations[
            providerReference
        ] = ProviderAllocationState.FAILED
    }
}