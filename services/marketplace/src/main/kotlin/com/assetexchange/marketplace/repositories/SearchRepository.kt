// Kotlin implementation placeholder: services/marketplace/src/main/kotlin/com/assetexchange/marketplace/repositories/SearchRepository.kt

package com.assetexchange.marketplace.repositories

import com.assetexchange.marketplace.models.AssetSearchDocument
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Repository
class SearchRepository {

    private val documents =
        ConcurrentHashMap<String, AssetSearchDocument>()

    fun save(document: AssetSearchDocument): AssetSearchDocument {
        documents[document.assetId] = document
        return document
    }

    fun findById(assetId: String): AssetSearchDocument? {
        return documents[assetId]
    }

    fun delete(assetId: String) {
        documents.remove(assetId)
    }

    fun search(
        query: String?,
        providerId: String?,
        type: String?,
        status: String?
    ): List<AssetSearchDocument> {

        return documents.values
            .asSequence()
            .filter { document ->
                providerId == null ||
                    document.providerId == providerId
            }
            .filter { document ->
                type == null ||
                    document.assetType.equals(type, ignoreCase = true)
            }
            .filter { document ->
                status == null ||
                    document.status.equals(status, ignoreCase = true)
            }
            .filter { document ->
                matchesQuery(document, query)
            }
            .sortedByDescending { it.indexedAt }
            .toList()
    }

    fun searchAvailable(
        start: Instant,
        end: Instant,
        query: String?,
        type: String?
    ): List<AssetSearchDocument> {

        return documents.values
            .asSequence()
            .filter { document ->
                document.status.equals("ACTIVE", ignoreCase = true)
            }
            .filter { document ->
                type == null ||
                    document.assetType.equals(type, ignoreCase = true)
            }
            .filter { document ->
                matchesQuery(document, query)
            }
            .filter { document ->
                document.availableCapacity > 0
            }
            .filter { document ->
                document.availabilityWindows.any { window ->
                    window.start <= start && window.end >= end
                }
            }
            .sortedByDescending { it.availableCapacity }
            .toList()
    }

    private fun matchesQuery(
        document: AssetSearchDocument,
        query: String?
    ): Boolean {

        if (query == null) {
            return true
        }

        val normalized = query.lowercase()

        return document.name.lowercase().contains(normalized) ||
            document.description.orEmpty()
                .lowercase()
                .contains(normalized) ||
            document.assetType.lowercase().contains(normalized)
    }

    fun deleteAll() {
        documents.clear()
    }

    fun count(): Int {
        return documents.size
    }
}