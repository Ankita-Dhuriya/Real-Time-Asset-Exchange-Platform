package com.assetexchange.allocation.services

import com.assetexchange.allocation.events.AllocationCompletedEvent
import com.assetexchange.allocation.events.AllocationCreatedEvent
import com.assetexchange.allocation.models.Allocation
import com.assetexchange.allocation.models.AllocationStatus
import com.assetexchange.allocation.providers.ProviderAdapter
import com.assetexchange.allocation.providers.ProviderAllocationResult
import com.assetexchange.allocation.providers.ProviderAllocationState
import com.assetexchange.allocation.providers.ProviderTimeoutException
import com.assetexchange.allocation.providers.ProviderTransientException
import com.assetexchange.allocation.repositories.AllocationRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class AllocationService(
    private val repository: AllocationRepository,
    private val resourceMatcher: ResourceMatcher,
    private val providerAdapter: ProviderAdapter,
    private val clock: Clock = Clock.systemUTC(),
    private val maxAttempts: Int = 3,
    private val retryDelayMs: Long = 50L,
    private val sleeper: (Long) -> Unit = { delayMs -> Thread.sleep(delayMs) }
) {

    init {
        require(maxAttempts >= 1) { "maxAttempts must be >= 1" }
        require(retryDelayMs >= 0L) { "retryDelayMs must be >= 0" }
    }

    fun allocate(
        reservationId: String,
        assetId: String,
        providerId: String,
        quantity: Int
    ): Allocation {

        require(reservationId.isNotBlank())
        require(assetId.isNotBlank())
        require(providerId.isNotBlank())
        require(quantity > 0)

        repository.findByReservationId(reservationId)?.let {
            return it
        }

        val resource = resourceMatcher.match(
            assetId = assetId,
            providerId = providerId,
            quantity = quantity
        )

        val now = Instant.now(clock)
        val allocationId = UUID.randomUUID().toString()
        val idempotencyKey = "alloc-$reservationId"

        val pending = Allocation(
            id = allocationId,
            reservationId = reservationId,
            assetId = assetId,
            providerId = providerId,
            resourceId = resource.resourceId,
            quantity = quantity,
            status = AllocationStatus.PENDING,
            createdAt = now,
            updatedAt = now,
            providerReference = null,
            failureReason = null
        )

        repository.save(pending)

        var attempt = 1
        var lastReference: String? = null
        var lastException: Exception? = null

        while (attempt <= maxAttempts) {
            try {
                val providerResult: ProviderAllocationResult =
                    providerAdapter.allocate(
                        providerId = providerId,
                        resourceId = resource.resourceId,
                        quantity = quantity,
                        idempotencyKey = idempotencyKey
                    )

                val allocated = pending.copy(
                    status = AllocationStatus.ALLOCATED,
                    providerReference = providerResult.providerReference,
                    failureReason = null,
                    updatedAt = Instant.now(clock)
                )

                repository.save(allocated)
                AllocationCreatedEvent.from(allocated)
                return allocated
            } catch (timeout: ProviderTimeoutException) {
                lastException = timeout
                timeout.providerReference?.let { lastReference = it }

                if (attempt < maxAttempts) {
                    sleepBeforeRetry(attempt)
                    attempt++
                    continue
                }
            } catch (transient: ProviderTransientException) {
                lastException = transient
                transient.providerReference?.let { lastReference = it }

                if (attempt < maxAttempts) {
                    sleepBeforeRetry(attempt)
                    attempt++
                    continue
                }
            } catch (exception: Exception) {
                val failed = pending.copy(
                    status = AllocationStatus.FAILED,
                    failureReason = exception.message ?: "Provider allocation failed",
                    updatedAt = Instant.now(clock)
                )
                repository.save(failed)
                return failed
            }
        }

        return reconcileAfterRetries(
            pending = pending,
            providerId = providerId,
            providerReference = lastReference,
            lastException = lastException
        )
    }

    private fun reconcileAfterRetries(
        pending: Allocation,
        providerId: String,
        providerReference: String?,
        lastException: Exception?
    ): Allocation {
        val candidateReference = providerReference ?: pending.providerReference
        if (candidateReference != null) {
            val remoteState = runCatching {
                providerAdapter.getAllocationStatus(
                    providerId = providerId,
                    providerReference = candidateReference
                )
            }.getOrDefault(ProviderAllocationState.UNKNOWN)

            when (remoteState) {
                ProviderAllocationState.ALLOCATED,
                ProviderAllocationState.COMPLETED -> {
                    val reconciled = pending.copy(
                        status = AllocationStatus.ALLOCATED,
                        providerReference = candidateReference,
                        failureReason = null,
                        updatedAt = Instant.now(clock)
                    )
                    repository.save(reconciled)
                    AllocationCreatedEvent.from(reconciled)
                    return reconciled
                }

                ProviderAllocationState.FAILED -> {
                    val failed = pending.copy(
                        status = AllocationStatus.FAILED,
                        providerReference = candidateReference,
                        failureReason = lastException?.message
                            ?: "Provider reported allocation failed during reconciliation",
                        updatedAt = Instant.now(clock)
                    )
                    repository.save(failed)
                    return failed
                }

                ProviderAllocationState.UNKNOWN -> {
                    // Fall through to mark failed after exhausting retries and reconciliation.
                }
            }
        }

        val failed = pending.copy(
            status = AllocationStatus.FAILED,
            providerReference = candidateReference,
            failureReason = lastException?.message
                ?: "Provider allocation timed out after retries",
            updatedAt = Instant.now(clock)
        )

        repository.save(failed)
        return failed
    }

    private fun sleepBeforeRetry(attempt: Int) {
        val backoff = retryDelayMs * attempt
        if (backoff > 0L) {
            try {
                sleeper(backoff)
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
                throw ProviderTimeoutException(
                    message = "Interrupted while waiting to retry provider allocation",
                    cause = interrupted
                )
            }
        }
    }

    fun getAllocation(
        allocationId: String
    ): Allocation {
        return repository.findById(allocationId)
            ?: throw NoSuchElementException(
                "Allocation not found: $allocationId"
            )
    }

    fun complete(
        allocationId: String
    ): Allocation {

        val allocation = getAllocation(allocationId)

        require(
            allocation.status == AllocationStatus.ALLOCATED
        ) {
            "Only allocated resources can be completed"
        }

        val completed = allocation.copy(
            status = AllocationStatus.COMPLETED,
            updatedAt = Instant.now(clock)
        )

        repository.save(completed)

        AllocationCompletedEvent.from(completed)

        return completed
    }
}