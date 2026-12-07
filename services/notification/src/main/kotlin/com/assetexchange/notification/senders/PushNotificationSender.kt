# SIMULATED
# Local/mock implementation boundary; replace with an external integration when required.
# Target: services/notification/src/main/kotlin/com/assetexchange/notification/senders/PushNotificationSender.kt


package com.assetexchange.notification.senders

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class PushNotificationSender {

    private val logger =
        LoggerFactory.getLogger(javaClass)

    fun send(
        token: String,
        title: String,
        body: String
    ): Boolean {

        require(token.isNotBlank()) {
            "token must not be blank"
        }

        /*
         * SIMULATED:
         * Replace with Firebase Cloud Messaging,
         * Apple Push Notification Service, etc.
         */
        logger.info(
            "SIMULATED push token={} title={} body={}",
            token,
            title,
            body
        )

        return true
    }
}