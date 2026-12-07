// Kotlin implementation placeholder: services/pricing/src/main/kotlin/com/assetexchange/pricing/models/PriceRule.kt

package com.assetexchange.pricing.models

import java.math.BigDecimal

data class PriceRule(
    val id: String,
    val name: String,
    val multiplier: BigDecimal,
    val priority: Int,
    val enabled: Boolean = true
) {

    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
        require(multiplier >= BigDecimal.ZERO)
    }
}