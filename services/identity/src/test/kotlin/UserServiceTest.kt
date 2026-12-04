// Kotlin implementation placeholder: services/identity/src/test/kotlin/UserServiceTest.kt

package com.assetexchange.identity

import com.assetexchange.identity.models.Role
import com.assetexchange.identity.repositories.UserRepository
import com.assetexchange.identity.services.UserService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UserServiceTest {

    private lateinit var repository: UserRepository
    private lateinit var service: UserService

    @BeforeEach
    fun setUp() {
        repository = UserRepository()

        service = UserService(
            repository,
            BCryptPasswordEncoder()
        )
    }

    @Test
    fun `creates user with USER role`() {
        val user = service.createUser(
            email = "alice@example.com",
            password = "password123",
            displayName = "Alice"
        )

        assertEquals(
            "alice@example.com",
            user.email
        )

        assertEquals(
            setOf(Role.USER),
            user.roles
        )

        assertTrue(
            user.passwordHash != "password123"
        )
    }

    @Test
    fun `email lookup is case insensitive`() {
        service.createUser(
            email = "Alice@Example.com",
            password = "password123",
            displayName = "Alice"
        )

        val user =
            service.findByEmail(
                "ALICE@EXAMPLE.COM"
            )

        assertEquals(
            "alice@example.com",
            user.email
        )
    }

    @Test
    fun `duplicate email is rejected`() {
        service.createUser(
            email = "alice@example.com",
            password = "password123",
            displayName = "Alice"
        )

        assertThrows<IllegalArgumentException> {
            service.createUser(
                email = "alice@example.com",
                password = "another-password",
                displayName = "Alice 2"
            )
        }
    }

    @Test
    fun `short password is rejected`() {
        assertThrows<IllegalArgumentException> {
            service.createUser(
                email = "alice@example.com",
                password = "short",
                displayName = "Alice"
            )
        }
    }

    @Test
    fun `admin role can be assigned`() {
        val user = service.createUser(
            email = "alice@example.com",
            password = "password123",
            displayName = "Alice"
        )

        val updated =
            service.assignRole(
                user.id,
                Role.ADMIN
            )

        assertTrue(
            Role.ADMIN in updated.roles
        )
    }
}