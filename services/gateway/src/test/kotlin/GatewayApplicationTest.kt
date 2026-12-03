package com.assetexchange.gateway

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class GatewayApplicationTest {

    @Autowired
    lateinit var webTestClient: WebTestClient

    @Test
    fun contextLoads() {
        webTestClient
            .get()
            .uri("/actuator/health")
            .exchange()
            .expectStatus()
            .isOk
    }

    @Test
    fun protectedEndpointRequiresAuthentication() {
        webTestClient
            .get()
            .uri("/api/assets")
            .exchange()
            .expectStatus()
            .isUnauthorized
    }

    @Test
    fun protectedEndpointAcceptsValidToken() {
        webTestClient
            .get()
            .uri("/api/assets")
            .header(
                "Authorization",
                "Bearer dev-token"
            )
            .exchange()
            .expectStatus()
            .isOk
            .expectHeader()
            .exists("X-Correlation-ID")
    }

    @Test
    fun correlationIdIsPropagated() {
        webTestClient
            .get()
            .uri("/api/assets")
            .header(
                "Authorization",
                "Bearer dev-token"
            )
            .header(
                "X-Correlation-ID",
                "test-correlation-id"
            )
            .exchange()
            .expectStatus()
            .isOk
            .expectHeader()
            .valueEquals(
                "X-Correlation-ID",
                "test-correlation-id"
            )
    }
}