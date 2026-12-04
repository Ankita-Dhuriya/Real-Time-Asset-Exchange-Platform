// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/controllers/ProviderAssetController.kt

package com.assetexchange.asset.controllers

import com.assetexchange.asset.models.Asset
import com.assetexchange.asset.services.AssetService
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/providers/{providerId}/assets")
class ProviderAssetController(
    private val assetService: AssetService
) {

    @GetMapping
    fun listProviderAssets(
        @PathVariable providerId: String
    ): List<AssetResponse> {

        return assetService
            .listProviderAssets(providerId)
            .map { it.toResponse() }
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