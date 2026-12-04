// Kotlin implementation placeholder: services/reservation/src/main/kotlin/com/assetexchange/reservation/ReservationApplication.kt

package com.assetexchange.reservation

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ReservationApplication

fun main(args: Array<String>) {
    runApplication<ReservationApplication>(*args)
}