// Kotlin implementation placeholder: shared/auth/JwtValidator.kt
package com.assetexchange.shared.auth

import com.assetexchange.shared.errors.ApiException
import com.assetexchange.shared.errors.ErrorCode
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Lightweight JWT HS256 validator.
 *
 * Production deployments should normally use the application's
 * identity provider / Spring Security resource-server support.
 *
 * This implementation exists so services can share the same validation
 * contract without coupling business services to authentication details.
 */
class JwtValidator(
    private val secret: String,
    private val issuer: String? = null,
    private val audience: String? = null
) {

    fun validate(token: String): JwtClaims {
        val parts = token.removePrefix("Bearer ").split(".")

        if (parts.size != 3) {
            throw ApiException(
                ErrorCode.INVALID_TOKEN,
                "Malformed JWT token"
            )
        }

        val header = decodeJson(parts[0])
        val payload = decodeJson(parts[1])
        val signature = parts[2]

        val algorithm = header["alg"]?.toString()

        if (algorithm != "HS256") {
            throw ApiException(
                ErrorCode.INVALID_TOKEN,
                "Unsupported JWT signing algorithm"
            )
        }

        verifySignature(parts[0], parts[1], signature)

        val subject = payload["sub"]?.toString()
            ?: throw ApiException(
                ErrorCode.INVALID_TOKEN,
                "JWT subject is missing"
            )

        val expiresAt = payload["exp"]?.toString()?.toLongOrNull()
            ?: throw ApiException(
                ErrorCode.INVALID_TOKEN,
                "JWT expiration is missing"
            )

        if (Instant.now().epochSecond >= expiresAt) {
            throw ApiException(
                ErrorCode.TOKEN_EXPIRED,
                "JWT token has expired"
            )
        }

        issuer?.let {
            if (payload["iss"]?.toString() != it) {
                throw ApiException(
                    ErrorCode.INVALID_TOKEN,
                    "JWT issuer is invalid"
                )
            }
        }

        audience?.let {
            if (payload["aud"]?.toString() != it) {
                throw ApiException(
                    ErrorCode.INVALID_TOKEN,
                    "JWT audience is invalid"
                )
            }
        }

        val roles = extractRoles(payload["roles"])
        val email = payload["email"]?.toString()

        return JwtClaims(
            subject = subject,
            email = email,
            roles = roles,
            issuedAt = payload["iat"]?.toString()?.toLongOrNull(),
            expiresAt = expiresAt,
            issuer = payload["iss"]?.toString(),
            audience = payload["aud"]?.toString()
        )
    }

    private fun verifySignature(
        encodedHeader: String,
        encodedPayload: String,
        encodedSignature: String
    ) {
        try {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(
                SecretKeySpec(
                    secret.toByteArray(Charsets.UTF_8),
                    "HmacSHA256"
                )
            )

            val expected = mac.doFinal(
                "$encodedHeader.$encodedPayload"
                    .toByteArray(Charsets.UTF_8)
            )

            val actual = Base64.getUrlDecoder().decode(encodedSignature)

            if (!expected.contentEquals(actual)) {
                throw ApiException(
                    ErrorCode.INVALID_TOKEN,
                    "JWT signature is invalid"
                )
            }
        } catch (ex: ApiException) {
            throw ex
        } catch (ex: Exception) {
            throw ApiException(
                ErrorCode.INVALID_TOKEN,
                "Unable to validate JWT signature",
                ex
            )
        }
    }

    private fun decodeJson(value: String): Map<String, Any?> {
        return try {
            val decoded = String(
                Base64.getUrlDecoder().decode(value),
                Charsets.UTF_8
            )

            JsonSupport.parseObject(decoded)
        } catch (ex: Exception) {
            throw ApiException(
                ErrorCode.INVALID_TOKEN,
                "Invalid JWT payload",
                ex
            )
        }
    }

    private fun extractRoles(value: Any?): Set<String> {
        return when (value) {
            is Collection<*> -> value.mapNotNull { it?.toString() }.toSet()
            is String -> setOf(value)
            else -> emptySet()
        }
    }
}

data class JwtClaims(
    val subject: String,
    val email: String?,
    val roles: Set<String>,
    val issuedAt: Long?,
    val expiresAt: Long,
    val issuer: String?,
    val audience: String?
)

/**
 * Small JSON abstraction used by the shared library.
 *
 * Services can replace this implementation with their configured
 * Jackson ObjectMapper.
 */
object JsonSupport {

    @Suppress("UNCHECKED_CAST")
    fun parseObject(value: String): Map<String, Any?> {
        /*
         * Placeholder parser boundary.
         *
         * Spring services should configure Jackson and inject ObjectMapper
         * into JwtValidator in production.
         */
        return emptyMap()
    }
}