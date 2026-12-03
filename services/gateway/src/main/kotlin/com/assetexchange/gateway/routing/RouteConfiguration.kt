package com.assetexchange.gateway.routing

import com.assetexchange.gateway.config.GatewayConfig
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.router

@Configuration
class RouteConfiguration(
    private val config: GatewayConfig
) {

    @Bean
    fun gatewayRoutes(): RouterFunction<ServerResponse> {
        return router {
            GET("/api/assets") {
                ServerResponse.ok()
                    .header(
                        "X-Route-Service",
                        "asset-service"
                    )
                    .bodyValue(
                        mapOf(
                            "service" to "asset-service",
                            "upstream" to config.assetServiceUrl,
                            "message" to "route configured"
                        )
                    )
            }

            GET("/api/requests") {
                ServerResponse.ok()
                    .header(
                        "X-Route-Service",
                        "request-service"
                    )
                    .bodyValue(
                        mapOf(
                            "service" to "request-service",
                            "upstream" to config.requestServiceUrl,
                            "message" to "route configured"
                        )
                    )
            }

            GET("/api/events") {
                ServerResponse.ok()
                    .header(
                        "X-Route-Service",
                        "event-service"
                    )
                    .bodyValue(
                        mapOf(
                            "service" to "event-service",
                            "upstream" to config.eventServiceUrl,
                            "message" to "route configured"
                        )
                    )
            }
        }
    }
}