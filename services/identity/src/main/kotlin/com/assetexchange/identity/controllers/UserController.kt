// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/controllers/UserController.kt

package com.assetexchange.identity.controllers

import com.assetexchange.identity.models.Role
import com.assetexchange.identity.models.User
import com.assetexchange.identity.services.AuthenticationService
import com.assetexchange.identity.services.UserService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

data class UserResponse(
    val id: String,
    val email: String,
    val displayName: String,
    val roles: Set<String>,
    val enabled: Boolean,
    val createdAt: String
)

@RestController
@RequestMapping("/users")
class UserController(
    private val userService: UserService,
    private val authenticationService:
        AuthenticationService
) {

    @GetMapping("/me")
    fun currentUser(
        @RequestHeader("Authorization")
        authorization: String
    ): UserResponse {

        val user = authenticatedUser(authorization)

        return user.toResponse()
    }

    @GetMapping("/{id}")
    fun getUser(
        @RequestHeader("Authorization")
        authorization: String,
        @PathVariable id: UUID
    ): UserResponse {

        authenticatedUser(authorization)

        return userService
            .findById(id)
            .toResponse()
    }

    @PostMapping("/{id}/roles/{role}")
    @ResponseStatus(HttpStatus.OK)
    fun assignRole(
        @RequestHeader("Authorization")
        authorization: String,
        @PathVariable id: UUID,
        @PathVariable role: Role
    ): UserResponse {

        val currentUser =
            authenticatedUser(authorization)

        if (Role.ADMIN !in currentUser.roles) {
            throw org.springframework.web.server
                .ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin role required"
                )
        }

        return userService
            .assignRole(id, role)
            .toResponse()
    }

    private fun authenticatedUser(
        authorization: String
    ): User {

        if (
            !authorization.startsWith("Bearer ")
        ) {
            throw org.springframework.web.server
                .ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Bearer token required"
                )
        }

        val token =
            authorization.removePrefix("Bearer ")
                .trim()

        if (token.isBlank()) {
            throw org.springframework.web.server
                .ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid token"
                )
        }

        return authenticationService
            .validateToken(token)
            ?: throw org.springframework.web.server
                .ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token"
                )
    }

    private fun User.toResponse():
        UserResponse {

        return UserResponse(
            id = id.toString(),
            email = email,
            displayName = displayName,
            roles = roles.map { it.name }.toSet(),
            enabled = enabled,
            createdAt = createdAt.toString()
        )
    }
}