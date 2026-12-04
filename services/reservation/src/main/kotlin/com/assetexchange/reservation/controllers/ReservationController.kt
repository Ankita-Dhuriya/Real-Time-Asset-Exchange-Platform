// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/controllers/ReservationController.kt

package com.assetexchange.reservation.controllers

import com.assetexchange.reservation.models.Reservation
import com.assetexchange.reservation.services.CancellationService
import com.assetexchange.reservation.services.ReservationService
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/reservations")
class ReservationController(
    private val reservationService: ReservationService,
    private val cancellationService: CancellationService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestHeader("Idempotency-Key")
        idempotencyKey: String,

        @Valid
        @RequestBody
        request: CreateReservationRequest
    ): Reservation {

        return reservationService.createReservation(
            userId = request.userId,
            assetId = request.assetId,
            start = request.start,
            end = request.end,
            quantity = request.quantity,
            idempotencyKey = idempotencyKey
        )
    }

    @GetMapping("/{reservationId}")
    fun get(
        @PathVariable reservationId: String
    ): Reservation {
        return reservationService.getReservation(reservationId)
    }

    @PostMapping("/{reservationId}/confirm")
    fun confirm(
        @PathVariable reservationId: String
    ): Reservation {
        return reservationService.confirmReservation(reservationId)
    }

    @PostMapping("/{reservationId}/cancel")
    fun cancel(
        @PathVariable reservationId: String
    ): Reservation {
        return cancellationService.cancelReservation(reservationId)
    }

    data class CreateReservationRequest(

        @field:NotBlank
        val userId: String,

        @field:NotBlank
        val assetId: String,

        val start: Instant,

        val end: Instant,

        @field:Min(1)
        val quantity: Int = 1
    )
}