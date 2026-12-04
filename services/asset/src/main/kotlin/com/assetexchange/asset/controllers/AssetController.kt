// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/controllers/AssetController.kt

package com.assetexchange.asset.controllers

import com.assetexchange.asset.models.Asset
import com.assetexchange.asset.models.AssetStatus
import com.assetexchange.asset.models.AssetType
import com.assetexchange.asset.services.AssetService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

data class CreateAssetRequest(
    @field:NotBlank
    val providerId: String,

    @field:NotBlank
    val name: String,

    val type: AssetType,

    val description: String = ""
)

data class UpdateAssetStatusRequest(
    val status: AssetStatus
)

data class AssetResponse(
    val id: UUID,
    val providerId: String,
    val name: String,
    val type: AssetType,
    val description: String,
    val status: AssetStatus,
    val createdAt: Instant,
    val updatedAt: Instant
)

@RestController
@RequestMapping("/api/assets")
class AssetController(
    private val assetService: AssetService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createAsset(
        @Valid
        @RequestBody
        request: CreateAssetRequest
    ): AssetResponse {

        return assetService.createAsset(
            providerId = request.providerId,
            name = request.name,
            type = request.type,
            description = request.description
        ).toResponse()
    }

    @GetMapping
    fun listAssets(): List<AssetResponse> {
        return assetService.listAssets()
            .map { it.toResponse() }
    }

    @GetMapping("/{assetId}")
    fun getAsset(
        @PathVariable assetId: UUID
    ): AssetResponse {
        return assetService
            .getAsset(assetId)
            .toResponse()
    }

    @PatchMapping("/{assetId}/status")
    fun updateStatus(
        @PathVariable assetId: UUID,
        @RequestBody request:
            UpdateAssetStatusRequest
    ): AssetResponse {

        return assetService.updateStatus(
            assetId = assetId,
            status = request.status
        ).toResponse()
    }

    private fun Asset.toResponse():
        AssetResponse {

        return AssetResponse(
            id = id,
            providerId = providerId,
            name = name,
            type = type,
            description = description,
            status = status,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}