// Kotlin implementation placeholder: services/allocation/src/test/kotlin/ResourceMatcherTest.kt
package com.assetexchange.allocation

import com.assetexchange.allocation.services.ResourceMatcher
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ResourceMatcherTest {

    private val matcher = ResourceMatcher()

    @Test
    fun `should match resource deterministically`() {

        val result =
            matcher.match(
                assetId = "asset-1",
                providerId = "provider-1",
                quantity = 3
            )

        assertEquals(
            "provider-1:asset-1",
            result.resourceId
        )

        assertEquals(
            3,
            result.quantity
        )
    }

    @Test
    fun `should reject invalid quantity`() {

        kotlin.test.assertFailsWith<IllegalArgumentException> {

            matcher.match(
                assetId = "asset-1",
                providerId = "provider-1",
                quantity = 0
            )
        }
    }
}