// Kotlin implementation placeholder: services/asset/src/main/kotlin/com/assetexchange/asset/models/Availability.kt

package com.assetexchange.asset.models

import java.time.Instant
import java.util.UUID

data class Availability(
    val id: UUID = UUID.randomUUID(),
    val assetId: UUID,
    val start: Instant,
    val end: Instant
) {

    init {
        require(end.isAfter(start)) {
            "availability end must be after start"
        }
    }

    fun overlaps(
        requestedStart: Instant,
        requestedEnd: Instant
    ): Boolean {
        return requestedStart.isBefore(end) &&
            requestedEnd.isAfter(start)
    }
}