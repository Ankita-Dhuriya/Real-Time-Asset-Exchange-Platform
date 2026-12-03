// Kotlin implementation placeholder: shared/errors/ApiException.kt
package com.assetexchange.shared.errors

class ApiException(
    val errorCode: ErrorCode,
    override val message: String = errorCode.defaultMessage,
    override val cause: Throwable? = null
) : RuntimeException(message, cause)