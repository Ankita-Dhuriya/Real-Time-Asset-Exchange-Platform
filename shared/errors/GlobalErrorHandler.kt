// Kotlin implementation placeholder: shared/errors/GlobalErrorHandler.kt
package com.assetexchange.shared.errors

import java.time.Instant
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalErrorHandler {

    @ExceptionHandler(ApiException::class)
    fun handleApiException(
        exception: ApiException
    ): ResponseEntity<ErrorResponse> {

        val response = ErrorResponse(
            code = exception.errorCode.name,
            message = exception.message ?: exception.errorCode.defaultMessage,
            timestamp = Instant.now()
        )

        return ResponseEntity
            .status(exception.errorCode.httpStatus)
            .body(response)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(
        exception: MethodArgumentNotValidException
    ): ResponseEntity<ErrorResponse> {

        val details = exception.bindingResult.fieldErrors
            .associate {
                it.field to (it.defaultMessage ?: "Invalid value")
            }

        return ResponseEntity
            .badRequest()
            .body(
                ErrorResponse(
                    code = ErrorCode.VALIDATION_ERROR.name,
                    message = ErrorCode.VALIDATION_ERROR.defaultMessage,
                    timestamp = Instant.now(),
                    details = details
                )
            )
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(
        exception: Exception
    ): ResponseEntity<ErrorResponse> {

        return ResponseEntity
            .status(500)
            .body(
                ErrorResponse(
                    code = ErrorCode.INTERNAL_ERROR.name,
                    message = ErrorCode.INTERNAL_ERROR.defaultMessage,
                    timestamp = Instant.now()
                )
            )
    }
}

data class ErrorResponse(
    val code: String,
    val message: String,
    val correlationId: String? = null,
    val timestamp: Instant,
    val details: Map<String, Any?>? = null
)