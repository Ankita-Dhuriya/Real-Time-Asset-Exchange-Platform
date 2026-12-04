package com.assetexchange.reservation.scheduler

import com.assetexchange.reservation.services.ReservationExpirationService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicBoolean

@Component
class ReservationExpirationJob(
    private val expirationService: ReservationExpirationService
) {

    private val logger = LoggerFactory.getLogger(ReservationExpirationJob::class.java)
    private val running = AtomicBoolean(false)

    @Scheduled(
        fixedDelayString = "\${reservation.expiration.job-delay-ms:30000}"
    )
    fun expireReservations(): Int {
        if (!running.compareAndSet(false, true)) {
            logger.debug("Skipping overlapping reservation expiration job execution")
            return 0
        }

        return try {
            expirationService.expirePendingReservations()
        } catch (ex: Exception) {
            logger.error("Failed during scheduled reservation expiration run", ex)
            throw ex
        } finally {
            running.set(false)
        }
    }
}