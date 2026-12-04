// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/scheduler/ReservationExpirationJob.kt

package com.assetexchange.reservation.scheduler

import com.assetexchange.reservation.services.ReservationExpirationService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class ReservationExpirationJob(
    private val expirationService: ReservationExpirationService
) {

    @Scheduled(
        fixedDelayString = "\${reservation.expiration.job-delay-ms:30000}"
    )
    fun expireReservations() {

        expirationService.expirePendingReservations()
    }
}