// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/repositories/UserRepository.kt
package com.assetexchange.identity.repositories

import com.assetexchange.identity.models.User
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class UserRepository {

    private val usersById =
        ConcurrentHashMap<UUID, User>()

    private val userIdsByEmail =
        ConcurrentHashMap<String, UUID>()

    fun save(user: User): User {
        val normalizedEmail = normalizeEmail(user.email)

        usersById[user.id] = user
        userIdsByEmail[normalizedEmail] = user.id

        return user
    }

    fun findById(id: UUID): User? {
        return usersById[id]
    }

    fun findByEmail(email: String): User? {
        val id = userIdsByEmail[
            normalizeEmail(email)
        ] ?: return null

        return usersById[id]
    }

    fun existsByEmail(email: String): Boolean {
        return userIdsByEmail.containsKey(
            normalizeEmail(email)
        )
    }

    fun deleteAll() {
        usersById.clear()
        userIdsByEmail.clear()
    }

    private fun normalizeEmail(email: String): String {
        return email.trim().lowercase()
    }
}