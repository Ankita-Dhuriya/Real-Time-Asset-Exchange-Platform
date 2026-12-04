// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/services/SearchService.kt

package com.assetexchange.marketplace.services

import com.assetexchange.marketplace.models.AssetSearchDocument
import com.assetexchange.marketplace.repositories.SearchRepository
import org.springframework.stereotype.Service

@Service
class SearchService(
    private val searchRepository: SearchRepository
) {

    fun search(
        query: String?,
        providerId: String?,
        type: String?,
        status: String?,
        page: Int,
        size: Int
    ): SearchResult {

        require(page >= 0) {
            "Page must be greater than or equal to zero"
        }

        require(size in 1..100) {
            "Size must be between 1 and 100"
        }

        val normalizedQuery = query
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        val all = searchRepository.search(
            query = normalizedQuery,
            providerId = providerId,
            type = type,
            status = status
        )

        val from = page * size

        if (from >= all.size) {
            return SearchResult(
                items = emptyList(),
                page = page,
                size = size,
                total = all.size.toLong()
            )
        }

        val to = minOf(from + size, all.size)

        return SearchResult(
            items = all.subList(from, to),
            page = page,
            size = size,
            total = all.size.toLong()
        )
    }

    fun index(document: AssetSearchDocument) {
        searchRepository.save(document)
    }

    fun delete(assetId: String) {
        searchRepository.delete(assetId)
    }

    fun get(assetId: String): AssetSearchDocument? {
        return searchRepository.findById(assetId)
    }
}

data class SearchResult(
    val items: List<AssetSearchDocument>,
    val page: Int,
    val size: Int,
    val total: Long
)