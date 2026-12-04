// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/services/AllocationReconciliationService.kt
package com.assetexchange.allocation.services

import com.assetexchange.allocation.models.AllocationStatus
import com.assetexchange.allocation.providers.ProviderAdapter
import com.assetexchange.allocation.repositories.AllocationRepository
import org.springframework.stereotype.Service

@Service
class AllocationReconciliationService(
    private val repository: AllocationRepository,
    private val providerAdapter: ProviderAdapter
) {

    fun reconcile(): Int {

        val candidates =
            repository.findByStatus(AllocationStatus.ALLOCATED)

        var reconciled = 0

        candidates.forEach { allocation ->

            val providerReference =
                allocation.providerReference
                    ?: return@forEach

            val state =
                providerAdapter.getAllocationStatus(
                    providerId = allocation.providerId,
                    providerReference = providerReference
                )

            when (state) {

                ProviderAllocationState.ALLOCATED -> {
                    // Already consistent.
                }

                ProviderAllocationState.COMPLETED -> {
                    repository.save(
                        allocation.copy(
                            status = AllocationStatus.COMPLETED
                        )
                    )
                    reconciled++
                }

                ProviderAllocationState.FAILED -> {
                    repository.save(
                        allocation.copy(
                            status = AllocationStatus.FAILED,
                            failureReason =
                                "Provider reported allocation failure"
                        )
                    )
                    reconciled++
                }

                ProviderAllocationState.UNKNOWN -> {
                    // Keep current state and retry later.
                }
            }
        }

        return reconciled
    }
}