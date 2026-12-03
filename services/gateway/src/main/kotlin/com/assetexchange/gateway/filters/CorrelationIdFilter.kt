// Kotlin implementation placeholder: services/gateway/src/main/kotlin/com/assetexchange/gateway/filters/CorrelationIdFilter.kt

package com.assetexchange.gateway.filters

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebFilter
import org.springframework.web.server.WebFilterChain
import reactor.core.publisher.Mono
import java.util.UUID

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
class CorrelationIdFilter : WebFilter {

    companion object {
        const val HEADER = "X-Correlation-ID"
    }

    override fun filter(
        exchange: ServerWebExchange,
        chain: WebFilterChain
    ): Mono<Void> {

        val incomingId = exchange.request
            .headers
            .getFirst(HEADER)

        val correlationId =
            incomingId
                ?.takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString()

        val mutatedRequest = exchange.request
            .mutate()
            .header(HEADER, correlationId)
            .build()

        val mutatedExchange = exchange
            .mutate()
            .request(mutatedRequest)
            .build()

        mutatedExchange.response.headers.set(
            HEADER,
            correlationId
        )

        return chain.filter(mutatedExchange)
    }
}