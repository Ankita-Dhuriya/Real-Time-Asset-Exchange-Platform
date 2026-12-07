// Kotlin implementation placeholder: tests/integration/kafka-integration-test.kt
package com.assetexchange.tests.integration

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringDeserializer
import org.apache.kafka.common.serialization.StringSerializer
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.Properties
import java.util.UUID

class KafkaIntegrationTest {

    private val bootstrapServers =
        System.getenv("KAFKA_BOOTSTRAP_SERVERS")
            ?: "localhost:9092"

    @Test
    fun `should publish and consume domain event`() {
        val topic = "asset-exchange.integration-test"

        val producerProperties = Properties().apply {
            put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
            )
            put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer::class.java
            )
            put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer::class.java
            )
        }

        val consumerProperties = Properties().apply {
            put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
            )
            put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "integration-test-${UUID.randomUUID()}"
            )
            put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer::class.java
            )
            put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer::class.java
            )
            put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "latest"
            )
        }

        KafkaProducer<String, String>(
            producerProperties
        ).use { producer ->

            KafkaConsumer<String, String>(
                consumerProperties
            ).use { consumer ->

                consumer.subscribe(listOf(topic))

                val eventId = UUID.randomUUID().toString()

                producer.send(
                    ProducerRecord(
                        topic,
                        eventId,
                        """{"eventId":"$eventId"}"""
                    )
                ).get()

                var found = false
                val deadline =
                    System.currentTimeMillis() + 10_000

                while (
                    System.currentTimeMillis() < deadline &&
                    !found
                ) {
                    val records =
                        consumer.poll(Duration.ofMillis(500))

                    found = records.any {
                        it.value().contains(eventId)
                    }
                }

                assertTrue(found)
            }
        }
    }
}