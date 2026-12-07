package com.assetexchange.shared.tracing

import com.assetexchange.shared.logging.StructuredLogger
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.context.annotation.Configuration
import org.springframework.web.filter.OncePerRequestFilter

@Configuration
class TracingConfig : OncePerRequestFilter() {

    private val logger = StructuredLogger.get(TracingConfig::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val correlationId = CorrelationId.normalize(
            request.getHeader(CorrelationId.HEADER_NAME)
        )
        val startNanos = System.nanoTime()

        MDC.put(
            CorrelationId.HEADER_NAME,
            correlationId
        )
        MDC.put(
            CorrelationId.MDC_KEY,
            correlationId
        )

        response.setHeader(
            CorrelationId.HEADER_NAME,
            correlationId
        )

        var status = HttpServletResponse.SC_OK
        try {
            filterChain.doFilter(request, response)
            status = response.status
        } finally {
            val elapsedNanos = (System.nanoTime() - startNanos).coerceAtLeast(0L)
            response.setHeader(
                LATENCY_MS_HEADER,
                String.format(java.util.Locale.ROOT, "%.3f", elapsedNanos / 1_000_000.0)
            )
            logger.latency(
                message = "HTTP request completed",
                operation = "${request.method} ${request.requestURI}",
                elapsedNanos = elapsedNanos,
                extraFields = mapOf(
                    "status" to status,
                    "correlationId" to correlationId
                )
            )
            MDC.remove(CorrelationId.HEADER_NAME)
            MDC.remove(CorrelationId.MDC_KEY)
        }
    }

    companion object {
        const val LATENCY_MS_HEADER = "X-Response-Time-Ms"
    }
}