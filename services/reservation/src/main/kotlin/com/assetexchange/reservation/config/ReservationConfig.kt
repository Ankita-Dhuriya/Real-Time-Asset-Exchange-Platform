// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/config/ReservationConfig.kt

package com.assetexchange.reservation.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
@ConfigurationProperties(prefix = "reservation")
class ReservationConfig {

    var pendingReservationTtl: Duration =
        Duration.ofMinutes(15)

    var expiration = Expiration()

    class Expiration {
        var jobDelayMs: Long = 30_000
    }
}