// Kotlin implementation placeholder: shared/tracing/TracingConfig.kt
package com.assetexchange.shared.tracing

import org.slf4j.MDC
import org.springframework.context.annotation.Configuration
import org.springframework.web.filter.OncePerRequestFilter
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

@Configuration
class TracingConfig : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {

        val correlationId = CorrelationId.normalize(
            request.getHeader(CorrelationId.HEADER_NAME)
        )

        MDC.put(
            CorrelationId.HEADER_NAME,
            correlationId
        )

        response.setHeader(
            CorrelationId.HEADER_NAME,
            correlationId
        )

        try {
            filterChain.doFilter(request, response)
        } finally {
            MDC.remove(CorrelationId.HEADER_NAME)
        }
    }
}