// Kotlin implementation placeholder: shared/errors/ErrorCode.kt
package com.assetexchange.shared.errors

enum class ErrorCode(
    val httpStatus: Int,
    val defaultMessage: String
) {

    VALIDATION_ERROR(
        400,
        "Request validation failed"
    ),

    INVALID_REQUEST(
        400,
        "Invalid request"
    ),

    INVALID_TOKEN(
        401,
        "Invalid authentication token"
    ),

    TOKEN_EXPIRED(
        401,
        "Authentication token has expired"
    ),

    UNAUTHORIZED(
        401,
        "Authentication is required"
    ),

    FORBIDDEN(
        403,
        "Access denied"
    ),

    RESOURCE_NOT_FOUND(
        404,
        "Resource not found"
    ),

    RESOURCE_CONFLICT(
        409,
        "Resource conflict"
    ),

    IDEMPOTENCY_CONFLICT(
        409,
        "Idempotency key has already been used for a different request"
    ),

    CAPACITY_UNAVAILABLE(
        409,
        "Requested capacity is unavailable"
    ),

    RESERVATION_CONFLICT(
        409,
        "Reservation conflicts with an existing reservation"
    ),

    RATE_LIMIT_EXCEEDED(
        429,
        "Rate limit exceeded"
    ),

    DEPENDENCY_FAILURE(
        502,
        "Downstream dependency failed"
    ),

    SERVICE_UNAVAILABLE(
        503,
        "Service temporarily unavailable"
    ),

    INTERNAL_ERROR(
        500,
        "An unexpected error occurred"
    )
}