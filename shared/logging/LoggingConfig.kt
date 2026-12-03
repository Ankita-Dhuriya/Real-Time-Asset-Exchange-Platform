// Kotlin implementation placeholder: shared/logging/LoggingConfig.kt
package com.assetexchange.shared.logging

import org.slf4j.MDC
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.filter.OncePerRequestFilter
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

@Configuration
class LoggingConfig {

    @Bean
    fun requestLoggingFilter(): OncePerRequestFilter =
        object : OncePerRequestFilter() {

            override fun doFilterInternal(
                request: HttpServletRequest,
                response: HttpServletResponse,
                filterChain: FilterChain
            ) {
                val start = System.currentTimeMillis()

                try {
                    filterChain.doFilter(request, response)
                } finally {
                    val duration =
                        System.currentTimeMillis() - start

                    val logger =
                        StructuredLogger.get(LoggingConfig::class.java)

                    logger.info(
                        "HTTP request completed",
                        mapOf(
                            "method" to request.method,
                            "path" to request.requestURI,
                            "status" to response.status,
                            "durationMs" to duration,
                            "correlationId" to MDC.get("correlationId")
                        )
                    )
                }
            }
        }
}