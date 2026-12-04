package com.assetexchange.allocation.providers

interface ProviderAdapter {

    fun allocate(
        providerId: String,
        resourceId: String,
        quantity: Int,
        idempotencyKey: String? = null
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

class ProviderTimeoutException(
    message: String,
    val providerReference: String? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause)

class ProviderTransientException(
    message: String,
    val providerReference: String? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause)