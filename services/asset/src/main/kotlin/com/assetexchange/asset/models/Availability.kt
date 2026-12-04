package com.assetexchange.asset.models

import java.time.Instant
import java.util.UUID

data class Availability(
    val id: UUID = UUID.randomUUID(),
    val assetId: UUID,
    val start: Instant,
    val end: Instant,
    val version: Long = 1L,
    val updatedAt: Instant = Instant.now()
) {

    init {
        require(end.isAfter(start)) {
            "availability end must be after start"
        }
        require(version >= 1L) {
            "availability version must be >= 1"
        }
    }

    fun overlaps(
        requestedStart: Instant,
        requestedEnd: Instant
    ): Boolean {
        return requestedStart.isBefore(end) &&
            requestedEnd.isAfter(start)
    }

    fun isStaleComparedTo(
        existing: Availability
    ): Boolean {
        if (version < existing.version) {
            return true
        }
        if (version == existing.version && updatedAt.isBefore(existing.updatedAt)) {
            return true
        }
        return false
    }
}