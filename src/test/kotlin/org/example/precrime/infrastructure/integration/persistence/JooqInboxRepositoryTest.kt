package org.example.precrime.infrastructure.integration.persistence

import org.assertj.core.api.Assertions.assertThat
import org.example.precrime.IntegrationTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime
import java.util.UUID

@IntegrationTest
@Transactional
class JooqInboxRepositoryTest(
    @Autowired private var repository: JooqInboxRepository,
) {
    @Test
    fun `insertIfNotExists should return true for new id`() {
        // GIVEN
        val id = UUID.randomUUID()
        val consumerGroup = "test-group"

        // WHEN
        val result = repository.insertIfNotExists(id, consumerGroup)

        // THEN
        assertThat(result).isTrue()
    }

    @Test
    fun `insertIfNotExists should return false for duplicate id`() {
        // GIVEN
        val id = UUID.randomUUID()
        val consumerGroup = "test-group"
        repository.insertIfNotExists(id, consumerGroup)

        // WHEN
        val result = repository.insertIfNotExists(id, consumerGroup)

        // THEN
        assertThat(result).isFalse()
    }

    @Test
    fun `insertIfNotExists should allow same id in different consumer groups`() {
        // GIVEN
        val id = UUID.randomUUID()
        repository.insertIfNotExists(id, "group-a")

        // WHEN
        val result = repository.insertIfNotExists(id, "group-b")

        // THEN
        assertThat(result).isTrue()
    }

    @Test
    fun `should delete entries processed before the cutoff`() {
        // GIVEN
        val firstId = UUID.randomUUID()
        val secondId = UUID.randomUUID()
        repository.insertIfNotExists(firstId, "group-a")
        repository.insertIfNotExists(secondId, "group-b")

        // WHEN
        val notOldEnough = repository.deleteProcessedBefore(OffsetDateTime.now().minusDays(7))

        // THEN
        assertThat(notOldEnough).isZero
        assertThat(repository.insertIfNotExists(firstId, "group-a")).isFalse

        // WHEN
        val deleted = repository.deleteProcessedBefore(OffsetDateTime.now().plusDays(1))

        // THEN
        assertThat(deleted).isEqualTo(2)
        assertThat(repository.insertIfNotExists(firstId, "group-a")).isTrue()
        assertThat(repository.insertIfNotExists(secondId, "group-b")).isTrue()
    }
}
