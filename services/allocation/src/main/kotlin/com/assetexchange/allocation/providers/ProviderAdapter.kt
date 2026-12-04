// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/providers/ProviderAdapter.kt
package com.assetexchange.allocation.providers

interface ProviderAdapter {

    fun allocate(
        providerId: String,
        resourceId: String,
        quantity: Int
    ): ProviderAllocationResult

    fun getAllocationStatus(
        providerId: String,
        providerReference: String
    ): ProviderAllocationState
}

data class ProviderAllocationResult(
    val providerReference: String
)

enum class ProviderAllocationState {
    ALLOCATED,
    COMPLETED,
    FAILED,
    UNKNOWN
}