// Kotlin implementation placeholder: services/gateway/src/main/kotlin/com/assetexchange/gateway/filters/AuthenticationFilter.kt

package com.assetexchange.gateway.filters

import com.assetexchange.gateway.config.GatewayConfig
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
class AuthenticationFilter(
    private val gatewayConfig: GatewayConfig
) : WebFilter {

    private val publicPaths = setOf(
        "/actuator/health",
        "/actuator/info"
    )

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain
    ): Mono<Void> {

        val path = exchange.request.path.value()

        if (publicPaths.contains(path)) {
            return chain.filter(exchange)
        }

        val authorization =
            exchange.request.headers.getFirst(
                HttpHeaders.AUTHORIZATION
            )

        if (authorization.isNullOrBlank()) {
            return unauthorized(exchange)
        }

        if (!authorization.startsWith("Bearer ")) {
            return unauthorized(exchange)
        }

        val token = authorization
            .removePrefix("Bearer ")
            .trim()

        if (token.isBlank() || token != gatewayConfig.authToken) {
            return unauthorized(exchange)
        }

        return chain.filter(exchange)
    }

    private fun unauthorized(
        exchange: ServerWebExchange
    ): Mono<Void> {
        exchange.response.statusCode = HttpStatus.UNAUTHORIZED
        return exchange.response.setComplete()
    }
}