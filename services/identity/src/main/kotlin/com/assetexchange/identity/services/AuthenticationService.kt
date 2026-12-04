// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/services/AuthenticationService.kt

package com.assetexchange.identity.services

import com.assetexchange.identity.models.Role
import com.assetexchange.identity.models.User
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@ConfigurationProperties(prefix = "identity.token")
data class TokenProperties(
    var secret: String = "development-only-secret-change-me",
    var expirationSeconds: Long = 3600
)

data class AuthenticationResult(
    val accessToken: String,
    val userId: UUID,
    val expiresInSeconds: Long
)

@Service
class AuthenticationService(
    private val userService: UserService,
    private val tokenProperties: TokenProperties
) {

    companion object {
        private const val TOKEN_VERSION = "v1"
    }

    fun authenticate(
        email: String,
        password: String
    ): AuthenticationResult {

        val user = try {
            userService.findByEmail(email)
        } catch (
            _: NoSuchElementException
        ) {
            throw BadCredentialsException(
                "Invalid credentials"
            )
        }

        if (!user.enabled) {
            throw BadCredentialsException(
                "User account is disabled"
            )
        }

        if (
            !userService.verifyPassword(
                user,
                password
            )
        ) {
            throw BadCredentialsException(
                "Invalid credentials"
            )
        }

        return issueToken(user)
    }

    fun issueToken(
        user: User
    ): AuthenticationResult {

        val expiresAt =
            System.currentTimeMillis() / 1000 +
                tokenProperties.expirationSeconds

        val roles = user.roles
            .map(Role::name)
            .sorted()
            .joinToString(",")

        val payload = listOf(
            TOKEN_VERSION,
            user.id.toString(),
            expiresAt.toString(),
            roles
        ).joinToString("|")

        val signature = sign(payload)

        val token = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(
                "$payload|$signature"
                    .toByteArray(StandardCharsets.UTF_8)
            )

        return AuthenticationResult(
            accessToken = token,
            userId = user.id,
            expiresInSeconds =
                tokenProperties.expirationSeconds
        )
    }

    fun validateToken(
        token: String
    ): User? {

        val decoded = try {
            String(
                Base64.getUrlDecoder().decode(token),
                StandardCharsets.UTF_8
            )
        } catch (_: IllegalArgumentException) {
            return null
        }

        val parts = decoded.split("|")

        if (parts.size != 5) {
            return null
        }

        val version = parts[0]
        val userId = parts[1]
        val expiresAt = parts[2]
        val roles = parts[3]
        val signature = parts[4]

        if (version != TOKEN_VERSION) {
            return null
        }

        val payload = listOf(
            version,
            userId,
            expiresAt,
            roles
        ).joinToString("|")

        val expectedSignature = sign(payload)

        if (
            !MessageDigest.isEqual(
                signature.toByteArray(),
                expectedSignature.toByteArray()
            )
        ) {
            return null
        }

        val expiration =
            expiresAt.toLongOrNull()
                ?: return null

        if (
            System.currentTimeMillis() / 1000 >=
            expiration
        ) {
            return null
        }

        val parsedUserId =
            try {
                UUID.fromString(userId)
            } catch (_: IllegalArgumentException) {
                return null
            }

        return try {
            userService.findById(parsedUserId)
        } catch (_: NoSuchElementException) {
            null
        }
    }

    private fun sign(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")

        val key = SecretKeySpec(
            tokenProperties.secret
                .toByteArray(StandardCharsets.UTF_8),
            "HmacSHA256"
        )

        mac.init(key)

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(
                mac.doFinal(
                    payload.toByteArray(
                        StandardCharsets.UTF_8
                    )
                )
            )
    }
}