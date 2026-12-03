// Kotlin implementation placeholder: shared/validation/ValidationUtils.kt
package com.assetexchange.shared.validation

import com.assetexchange.shared.errors.ApiException
import com.assetexchange.shared.errors.ErrorCode
import java.time.Instant
import java.util.UUID

object ValidationUtils {

    fun requireNotBlank(
        value: String?,
        field: String
    ): String {
        if (value.isNullOrBlank()) {
            throw ApiException(
                ErrorCode.VALIDATION_ERROR,
                "$field must not be blank"
            )
        }

        return value
    }

    fun requirePositive(
        value: Number,
        field: String
    ) {
        if (value.toDouble() <= 0) {
            throw ApiException(
                ErrorCode.VALIDATION_ERROR,
                "$field must be greater than zero"
            )
        }
    }

    fun requireNonNegative(
        value: Number,
        field: String
    ) {
        if (value.toDouble() < 0) {
            throw ApiException(
                ErrorCode.VALIDATION_ERROR,
                "$field must not be negative"
            )
        }
    }

    fun requireValidUuid(
        value: String,
        field: String
    ): UUID {
        return try {
            UUID.fromString(value)
        } catch (ex: IllegalArgumentException) {
            throw ApiException(
                ErrorCode.VALIDATION_ERROR,
                "$field must be a valid UUID"
            )
        }
    }

    fun requireEndAfterStart(
        start: Instant,
        end: Instant
    ) {
        if (!end.isAfter(start)) {
            throw ApiException(
                ErrorCode.VALIDATION_ERROR,
                "End time must be after start time"
            )
        }
    }

    fun requireMaxLength(
        value: String,
        maxLength: Int,
        field: String
    ) {
        if (value.length > maxLength) {
            throw ApiException(
                ErrorCode.VALIDATION_ERROR,
                "$field must not exceed $maxLength characters"
            )
        }
    }
}