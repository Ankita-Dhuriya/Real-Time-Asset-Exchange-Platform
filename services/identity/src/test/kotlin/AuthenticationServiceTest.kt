// Kotlin implementation placeholder: services/identity/src/test/kotlin/AuthenticationServiceTest.kt

package com.assetexchange.identity

import com.assetexchange.identity.models.User
import com.assetexchange.identity.repositories.UserRepository
import com.assetexchange.identity.services.AuthenticationService
import com.assetexchange.identity.services.TokenProperties
import com.assetexchange.identity.services.UserService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNull
import org.junit.jupiter.api.assertThrows
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AuthenticationServiceTest {

    private lateinit var repository: UserRepository
    private lateinit var userService: UserService
    private lateinit var authenticationService:
        AuthenticationService

    @BeforeEach
    fun setUp() {
        repository = UserRepository()

        userService = UserService(
            repository,
            BCryptPasswordEncoder()
        )

        authenticationService =
            AuthenticationService(
                userService,
                TokenProperties(
                    secret = "test-secret",
                    expirationSeconds = 3600
                )
            )
    }

    @Test
    fun `authenticate returns access token`() {
        val user = userService.createUser(
            email = "alice@example.com",
            password = "password123",
            displayName = "Alice"
        )

        val result =
            authenticationService.authenticate(
                email = user.email,
                password = "password123"
            )

        assertNotNull(result.accessToken)
        assertEquals(
            user.id,
            result.userId
        )
    }

    @Test
    fun `token can be validated`() {
        val user = userService.createUser(
            email = "alice@example.com",
            password = "password123",
            displayName = "Alice"
        )

        val result =
            authenticationService.issueToken(user)

        val validated =
            authenticationService.validateToken(
                result.accessToken
            )

        assertNotNull(validated)
        assertEquals(
            user.id,
            validated.id
        )
    }

    @Test
    fun `invalid token is rejected`() {
        assertNull(
            authenticationService.validateToken(
                "invalid-token"
            )
        )
    }

    @Test
    fun `wrong password is rejected`() {
        val user = userService.createUser(
            email = "alice@example.com",
            password = "password123",
            displayName = "Alice"
        )

        assertThrows<
            org.springframework.security
                .authentication
                .BadCredentialsException
        > {
            authenticationService.authenticate(
                email = user.email,
                password = "wrong-password"
            )
        }
    }
}