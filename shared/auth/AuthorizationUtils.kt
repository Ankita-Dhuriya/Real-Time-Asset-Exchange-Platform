// Kotlin implementation placeholder: shared/auth/AuthorizationUtils.kt
package com.assetexchange.shared.auth

import com.assetexchange.shared.errors.ApiException
import com.assetexchange.shared.errors.ErrorCode

object AuthorizationUtils {

    fun requireAuthenticated(): AuthenticationContext =
        AuthenticationContext.current()
            ?: throw ApiException(
                ErrorCode.UNAUTHORIZED,
                "Authentication is required"
            )

    fun requireRole(role: String) {
        val context = requireAuthenticated()

        if (!context.hasRole(role)) {
            throw ApiException(
                ErrorCode.FORBIDDEN,
                "Required role: $role"
            )
        }
    }

    fun requireAnyRole(vararg roles: String) {
        val context = requireAuthenticated()

        if (!context.hasAnyRole(*roles)) {
            throw ApiException(
                ErrorCode.FORBIDDEN,
                "Required one of roles: ${roles.joinToString(", ")}"
            )
        }
    }

    fun requireUser(userId: String) {
        val context = requireAuthenticated()

        if (context.userId != userId && !context.isAdmin()) {
            throw ApiException(
                ErrorCode.FORBIDDEN,
                "User is not authorized to access this resource"
            )
        }
    }

    fun requireProviderOrAdmin(providerId: String) {
        val context = requireAuthenticated()

        if (context.isAdmin()) {
            return
        }

        if (!context.isProvider()) {
            throw ApiException(
                ErrorCode.FORBIDDEN,
                "Provider authorization is required"
            )
        }

        if (context.userId != providerId) {
            throw ApiException(
                ErrorCode.FORBIDDEN,
                "Provider is not authorized for this resource"
            )
        }
    }
}