package com.assetexchange.asset.models

import java.time.Instant
import java.util.UUID

data class Capacity(
    val assetId: UUID,
    val total: Long,
    val available: Long,
    val reserved: Long = 0,
    val updatedAt: Instant = Instant.now()
) {

    init {
        require(total >= 0) {
            "total capacity cannot be negative"
        }

        require(available >= 0) {
            "available capacity cannot be negative"
        }

        require(reserved >= 0) {
            "reserved capacity cannot be negative"
        }

        require(reserved <= total) {
            "reserved capacity cannot exceed total capacity"
        }

        require(available <= Long.MAX_VALUE - reserved) {
            "available and reserved capacity overflow"
        }

        require(available + reserved <= total) {
            "available + reserved cannot exceed total capacity"
        }
    }
}