// Kotlin implementation placeholder: shared/validation/ValidationError.kt
package com.assetexchange.shared.validation

data class ValidationError(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null
) {

    companion object {

        fun required(
            field: String
        ): ValidationError =
            ValidationError(
                field = field,
                message = "$field is required"
            )

        fun invalid(
            field: String,
            message: String,
            rejectedValue: Any? = null
        ): ValidationError =
            ValidationError(
                field = field,
                message = message,
                rejectedValue = rejectedValue
            )
    }
}