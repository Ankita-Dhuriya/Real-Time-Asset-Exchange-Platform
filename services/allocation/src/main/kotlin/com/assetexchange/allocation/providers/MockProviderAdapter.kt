package com.assetexchange.allocation.providers

import org.springframework.stereotype.Component
import java.util.ArrayDeque
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue

@Component
class MockProviderAdapter : ProviderAdapter {

    private val allocations =
        ConcurrentHashMap<String, ProviderAllocationState>()

    private val queuedOutcomes =
        ConcurrentLinkedQueue<() -> ProviderAllocationResult>()

    private val statusOverrides =
        ConcurrentHashMap<String, ArrayDeque<ProviderAllocationState>>()

    override fun allocate(
        providerId: String,
        resourceId: String,
        quantity: Int,
        idempotencyKey: String?
    ): ProviderAllocationResult {

        require(providerId.isNotBlank())
        require(resourceId.isNotBlank())
        require(quantity > 0)

        queuedOutcomes.poll()?.let { outcome ->
            return outcome.invoke()
        }

        val reference =
            idempotencyKey?.takeIf { it.isNotBlank() }?.let { "mock-$it" }
                ?: "mock-${UUID.randomUUID()}"

        allocations[reference] = ProviderAllocationState.ALLOCATED

        return ProviderAllocationResult(
            providerReference = reference
        )
    }

    override fun getAllocationStatus(
        providerId: String,
        providerReference: String
    ): ProviderAllocationState {

        statusOverrides[providerReference]?.let { queue ->
            synchronized(queue) {
                if (queue.isNotEmpty()) {
                    val next = queue.removeFirst()
                    allocations[providerReference] = next
                    return next
                }
            }
        }

        return allocations[providerReference] ?: ProviderAllocationState.UNKNOWN
    }

    fun enqueueTimeout(
        message: String = "Provider allocation timed out",
        providerReference: String? = null
    ) {
        queuedOutcomes.add {
            if (providerReference != null) {
                allocations.putIfAbsent(providerReference, ProviderAllocationState.UNKNOWN)
            }
            throw ProviderTimeoutException(
                message = message,
                providerReference = providerReference
            )
        }
    }

    fun enqueueTransientFailure(
        message: String = "Provider temporarily unavailable",
        providerReference: String? = null
    ) {
        queuedOutcomes.add {
            throw ProviderTransientException(
                message = message,
                providerReference = providerReference
            )
        }
    }

    fun enqueueAllocationSuccess(
        providerReference: String = "mock-${UUID.randomUUID()}"
    ) {
        queuedOutcomes.add {
            allocations[providerReference] = ProviderAllocationState.ALLOCATED
            ProviderAllocationResult(providerReference = providerReference)
        }
    }

    fun enqueueStatusSequence(
        providerReference: String,
        vararg states: ProviderAllocationState
    ) {
        val queue = statusOverrides.computeIfAbsent(providerReference) { ArrayDeque() }
        synchronized(queue) {
            states.forEach { queue.addLast(it) }
        }
    }

    fun markCompleted(
        providerReference: String
    ) {
        allocations[providerReference] = ProviderAllocationState.COMPLETED
    }

    fun markFailed(
        providerReference: String
    ) {
        allocations[providerReference] = ProviderAllocationState.FAILED
    }

    fun reset() {
        allocations.clear()
        queuedOutcomes.clear()
        statusOverrides.clear()
    }
}