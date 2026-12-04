// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/services/UserService.kt

package com.assetexchange.identity.services

import com.assetexchange.identity.models.Role
import com.assetexchange.identity.models.User
import com.assetexchange.identity.repositories.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    fun createUser(
        email: String,
        password: String,
        displayName: String
    ): User {

        val normalizedEmail =
            email.trim().lowercase()

        validateEmail(normalizedEmail)
        validatePassword(password)
        validateDisplayName(displayName)

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw IllegalArgumentException(
                "A user with this email already exists"
            )
        }

        val user = User(
            email = normalizedEmail,
            passwordHash = passwordEncoder.encode(password),
            displayName = displayName.trim(),
            roles = setOf(Role.USER)
        )

        return userRepository.save(user)
    }

    fun findById(id: UUID): User {
        return userRepository.findById(id)
            ?: throw NoSuchElementException(
                "User not found"
            )
    }

    fun findByEmail(email: String): User {
        return userRepository.findByEmail(email)
            ?: throw NoSuchElementException(
                "User not found"
            )
    }

    fun verifyPassword(
        user: User,
        password: String
    ): Boolean {
        return passwordEncoder.matches(
            password,
            user.passwordHash
        )
    }

    fun assignRole(
        userId: UUID,
        role: Role
    ): User {
        val user = findById(userId)

        val updatedUser = user.copy(
            roles = user.roles + role
        )

        return userRepository.save(updatedUser)
    }

    private fun validateEmail(email: String) {
        if (
            email.isBlank() ||
            !email.contains("@") ||
            email.length > 320
        ) {
            throw IllegalArgumentException(
                "Invalid email address"
            )
        }
    }

    private fun validatePassword(password: String) {
        if (password.length < 8) {
            throw IllegalArgumentException(
                "Password must contain at least 8 characters"
            )
        }
    }

    private fun validateDisplayName(
        displayName: String
    ) {
        if (
            displayName.isBlank() ||
            displayName.length > 100
        ) {
            throw IllegalArgumentException(
                "Invalid display name"
            )
        }
    }
}