// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/services/AvailabilitySearchService.kt

package com.assetexchange.marketplace.services

import com.assetexchange.marketplace.repositories.SearchRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class AvailabilitySearchService(
    private val searchRepository: SearchRepository
) {

    fun search(
        start: Instant,
        end: Instant,
        query: String?,
        type: String?,
        page: Int,
        size: Int
    ): SearchResult {

        require(end.isAfter(start)) {
            "End time must be after start time"
        }

        require(page >= 0) {
            "Page must be greater than or equal to zero"
        }

        require(size in 1..100) {
            "Size must be between 1 and 100"
        }

        val results = searchRepository.searchAvailable(
            start = start,
            end = end,
            query = query?.trim()?.takeIf { it.isNotBlank() },
            type = type
        )

        val from = page * size

        if (from >= results.size) {
            return SearchResult(
                items = emptyList(),
                page = page,
                size = size,
                total = results.size.toLong()
            )
        }

        val to = minOf(from + size, results.size)

        return SearchResult(
            items = results.subList(from, to),
            page = page,
            size = size,
            total = results.size.toLong()
        )
    }
}