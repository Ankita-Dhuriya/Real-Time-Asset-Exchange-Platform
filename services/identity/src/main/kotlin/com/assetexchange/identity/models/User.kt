// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/models/User.kt

package com.assetexchange.identity.models

import java.time.Instant
import java.util.UUID

data class User(
    val id: UUID = UUID.randomUUID(),
    val email: String,
    val passwordHash: String,
    val displayName: String,
    val roles: Set<Role> = setOf(Role.USER),
    val enabled: Boolean = true,
    val createdAt: Instant = Instant.now()
)