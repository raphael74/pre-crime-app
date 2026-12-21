package org.example.precrime

import org.example.precrime.infrastructure.KafkaTopics.CRIME_FORESEEN_EVENT_TOPIC
import org.example.precrime.infrastructure.KafkaTopics.PRE_APOLOGY_ISSUED_EVENT_TOPIC
import org.example.precrime.infrastructure.KafkaTopics.PRE_ARREST_CANCELLED_EVENT_TOPIC
import org.example.precrime.infrastructure.KafkaTopics.PRE_ARREST_EXECUTED_EVENT_TOPIC
import org.junit.jupiter.api.Tag
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.kafka.test.context.EmbeddedKafka
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles

@Tag("integration")
@SpringBootTest
@EmbeddedKafka(
    topics = [
        CRIME_FORESEEN_EVENT_TOPIC,
        PRE_ARREST_EXECUTED_EVENT_TOPIC,
        PRE_ARREST_CANCELLED_EVENT_TOPIC,
        PRE_APOLOGY_ISSUED_EVENT_TOPIC,
    ],
    partitions = 1,
    brokerProperties = [
        "offsets.topic.replication.factor=1",
        "transaction.state.log.replication.factor=1",
        "transaction.state.log.min.isr=1",
    ],
    controlledShutdown = true,
)
@ActiveProfiles("integration-test")
@DirtiesContext
annotation class IntegrationTest
