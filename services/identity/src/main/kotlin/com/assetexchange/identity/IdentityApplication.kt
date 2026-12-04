// Kotlin implementation placeholder: services/identity/src/main/kotlin/com/assetexchange/identity/IdentityApplication.kt

package com.assetexchange.identity

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class IdentityApplication

fun main(args: Array<String>) {
    runApplication<IdentityApplication>(*args)
}