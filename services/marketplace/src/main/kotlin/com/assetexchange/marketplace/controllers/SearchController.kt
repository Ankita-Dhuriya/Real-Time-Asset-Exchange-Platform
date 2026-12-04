// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/controllers/SearchController.kt

package com.assetexchange.marketplace.controllers

import com.assetexchange.marketplace.models.AssetSearchDocument
import com.assetexchange.marketplace.services.AvailabilitySearchService
import com.assetexchange.marketplace.services.SearchService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/api/marketplace/search")
class SearchController(
    private val searchService: SearchService,
    private val availabilitySearchService: AvailabilitySearchService
) {

    @GetMapping
    fun search(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) providerId: String?,
        @RequestParam(required = false) type: String?,
        @RequestParam(required = false) status: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): SearchResponse {
        val result = searchService.search(
            query = q,
            providerId = providerId,
            type = type,
            status = status,
            page = page,
            size = size
        )

        return SearchResponse(
            items = result.items,
            page = result.page,
            size = result.size,
            total = result.total
        )
    }

    @GetMapping("/availability")
    fun searchByAvailability(
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        start: Instant,

        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        end: Instant,

        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) type: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): SearchResponse {

        val result = availabilitySearchService.search(
            start = start,
            end = end,
            query = q,
            type = type,
            page = page,
            size = size
        )

        return SearchResponse(
            items = result.items,
            page = result.page,
            size = result.size,
            total = result.total
        )
    }

    data class SearchResponse(
        val items: List<AssetSearchDocument>,
        val page: Int,
        val size: Int,
        val total: Long
    )
}