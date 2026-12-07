// Kotlin implementation placeholder: services/notification/src/main/kotlin/com/assetexchange/notification/senders/EmailSender.kt

package com.assetexchange.notification.senders

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class EmailSender {

    private val logger =
        LoggerFactory.getLogger(javaClass)

    fun send(
        recipient: String,
        subject: String,
        body: String
    ): Boolean {

        require(recipient.isNotBlank()) {
            "recipient must not be blank"
        }

        /*
         * SIMULATED:
         * Replace with SES, SendGrid, SMTP, etc.
         */
        logger.info(
            "SIMULATED email recipient={} subject={} body={}",
            recipient,
            subject,
            body
        )

        return true
    }
}