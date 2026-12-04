// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/controllers/AuthController.kt

package com.assetexchange.identity.controllers

import com.assetexchange.identity.services.AuthenticationResult
import com.assetexchange.identity.services.AuthenticationService
import com.assetexchange.identity.services.UserService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

data class RegisterRequest(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    val password: String,

    @field:NotBlank
    val displayName: String
)

data class LoginRequest(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    val password: String
)

data class AuthResponse(
    val accessToken: String,
    val tokenType: String,
    val userId: String,
    val expiresInSeconds: Long
)

@RestController
@RequestMapping("/auth")
class AuthController(
    private val userService: UserService,
    private val authenticationService:
        AuthenticationService
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(
        @Valid @RequestBody request: RegisterRequest
    ): AuthResponse {

        val user = userService.createUser(
            email = request.email,
            password = request.password,
            displayName = request.displayName
        )

        val result =
            authenticationService.issueToken(user)

        return result.toResponse()
    }

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody request: LoginRequest
    ): AuthResponse {

        return authenticationService
            .authenticate(
                email = request.email,
                password = request.password
            )
            .toResponse()
    }

    private fun AuthenticationResult.toResponse():
        AuthResponse {

        return AuthResponse(
            accessToken = accessToken,
            tokenType = "Bearer",
            userId = userId.toString(),
            expiresInSeconds = expiresInSeconds
        )
    }
}