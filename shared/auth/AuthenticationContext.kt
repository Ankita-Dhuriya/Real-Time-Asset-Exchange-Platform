// Kotlin implementation placeholder: shared/auth/AuthenticationContext.kt
package com.assetexchange.shared.auth

data class AuthenticationContext(
    val userId: String,
    val email: String? = null,
    val roles: Set<String> = emptySet(),
    val correlationId: String? = null
) {

    fun hasRole(role: String): Boolean =
        roles.contains(role)

    fun hasAnyRole(vararg requiredRoles: String): Boolean =
        requiredRoles.any { roles.contains(it) }

    fun isAdmin(): Boolean =
        hasRole("ADMIN")

    fun isProvider(): Boolean =
        hasRole("PROVIDER")

    companion object {
        private val holder = ThreadLocal<AuthenticationContext?>()

        fun set(context: AuthenticationContext) {
            holder.set(context)
        }

        fun current(): AuthenticationContext? =
            holder.get()

        fun require(): AuthenticationContext =
            current()
                ?: throw IllegalStateException(
                    "Authentication context is not available"
                )

        fun clear() {
            holder.remove()
        }
    }
}