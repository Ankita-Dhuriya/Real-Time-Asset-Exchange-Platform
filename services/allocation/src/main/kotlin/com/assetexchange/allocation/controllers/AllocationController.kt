// Kotlin implementation placeholder: services/allocation/src/main/kotlin/com/assetexchange/allocation/controllers/AllocationController.kt
package com.assetexchange.allocation.controllers

import com.assetexchange.allocation.models.Allocation
import com.assetexchange.allocation.services.AllocationService
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/allocations")
class AllocationController(
    private val allocationService: AllocationService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun allocate(
        @Valid @RequestBody request: CreateAllocationRequest
    ): Allocation {
        return allocationService.allocate(
            reservationId = request.reservationId,
            assetId = request.assetId,
            providerId = request.providerId,
            quantity = request.quantity
        )
    }

    @GetMapping("/{allocationId}")
    fun get(
        @PathVariable allocationId: String
    ): Allocation {
        return allocationService.getAllocation(allocationId)
    }

    @PostMapping("/{allocationId}/complete")
    fun complete(
        @PathVariable allocationId: String
    ): Allocation {
        return allocationService.complete(allocationId)
    }

    data class CreateAllocationRequest(

        @field:NotBlank
        val reservationId: String,

        @field:NotBlank
        val assetId: String,

        @field:NotBlank
        val providerId: String,

        @field:Min(1)
        val quantity: Int
    )
}