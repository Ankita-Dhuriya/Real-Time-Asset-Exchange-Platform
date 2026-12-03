// Kotlin implementation placeholder: services/gateway/src/main/kotlin/com/assetexchange/gateway/filters/RateLimitFilter.kt

package com.assetexchange.gateway.filters

import com.assetexchange.gateway.config.RateLimitConfig
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
class RateLimitFilter(
    private val config: RateLimitConfig
) : WebFilter {

    private data class Bucket(
        val windowStartMillis: AtomicLong,
        val count: AtomicLong
    )

    private val buckets =
        ConcurrentHashMap<String, Bucket>()

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain
    ): Mono<Void> {

        val clientKey = resolveClientKey(exchange)
        val now = System.currentTimeMillis()

        val bucket = buckets.computeIfAbsent(clientKey) {
            Bucket(
                windowStartMillis = AtomicLong(now),
                count = AtomicLong(0)
            )
        }

        val windowMillis =
            config.windowSeconds * 1000L

        val windowStart =
            bucket.windowStartMillis.get()

        if (now - windowStart >= windowMillis) {
            bucket.windowStartMillis.set(now)
            bucket.count.set(0)
        }

        val currentCount =
            bucket.count.incrementAndGet()

        exchange.response.headers.set(
            "X-RateLimit-Limit",
            config.requestsPerWindow.toString()
        )

        exchange.response.headers.set(
            "X-RateLimit-Remaining",
            maxOf(
                0,
                config.requestsPerWindow - currentCount
            ).toString()
        )

        if (currentCount > config.requestsPerWindow) {
            exchange.response.statusCode =
                HttpStatus.TOO_MANY_REQUESTS

            return exchange.response.setComplete()
        }

        return chain.filter(exchange)
    }

    private fun resolveClientKey(
        exchange: ServerWebExchange
    ): String {
        return exchange.request.headers
            .getFirst("X-Forwarded-For")
            ?.split(",")
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: exchange.request.remoteAddress
                ?.address
                ?.hostAddress
            ?: "unknown"
    }
}