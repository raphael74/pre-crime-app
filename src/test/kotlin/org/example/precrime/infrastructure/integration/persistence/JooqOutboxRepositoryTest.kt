package org.example.precrime.infrastructure.integration.persistence

import org.assertj.core.api.Assertions.assertThat
import org.example.precrime.IntegrationTest
import org.example.precrime.domain.perpetrator.PerpetratorId
import org.example.precrime.domain.prearrest.PreArrestExecutedEvent
import org.example.precrime.domain.prearrest.PreArrestId
import org.example.precrime.domain.vision.CrimeForeseenEvent
import org.example.precrime.domain.vision.CrimeType
import org.example.precrime.domain.vision.VisionId
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime

@IntegrationTest
@Transactional
class JooqOutboxRepositoryTest {
    @Autowired
    private lateinit var outboxRepository: JooqOutboxRepository

    @Test
    fun `should create and read an outbox entry`() {
        // GIVEN
        val testEvent = PreArrestExecutedEvent(PreArrestId(), VisionId(), PerpetratorId())

        // WHEN
        val id = outboxRepository.create(testEvent)

        // THEN
        val result = outboxRepository.findById(id)
        assertThat(result).isNotNull
        assertThat(result?.id).isEqualTo(id)
        assertThat(result?.event).isEqualTo(testEvent)
    }

    @Test
    fun `should find pending records for update`() {
        // GIVEN
        val id1 =
            outboxRepository.create(
                CrimeForeseenEvent(
                    VisionId(),
                    PerpetratorId(),
                    CrimeType.MURDER,
                    OffsetDateTime.now(),
                ),
            )
        val id2 = outboxRepository.create(PreArrestExecutedEvent(PreArrestId(), VisionId(), PerpetratorId()))

        // WHEN
        val pending = outboxRepository.findPendingForUpdate()

        // THEN
        assertThat(pending).hasSizeGreaterThanOrEqualTo(2)
        val pendingIds = pending.map { it.id }
        assertThat(pendingIds).contains(id1, id2)
    }

    @Test
    fun `should mark record as processed`() {
        // GIVEN
        val id = outboxRepository.create(PreArrestExecutedEvent(PreArrestId(), VisionId(), PerpetratorId()))

        // WHEN
        outboxRepository.markAsProcessed(id)

        // THEN
        val pending = outboxRepository.findPendingForUpdate()
        assertThat(pending.map { it.id }).doesNotContain(id)
    }

    @Test
    fun `should delete only processed entries processed before the cutoff`() {
        // GIVEN
        val processedId = outboxRepository.create(PreArrestExecutedEvent(PreArrestId(), VisionId(), PerpetratorId()))
        outboxRepository.markAsProcessed(processedId)
        val pendingId = outboxRepository.create(PreArrestExecutedEvent(PreArrestId(), VisionId(), PerpetratorId()))
        val invalidId = outboxRepository.create(PreArrestExecutedEvent(PreArrestId(), VisionId(), PerpetratorId()))
        outboxRepository.markAsInvalid(invalidId)

        // WHEN
        val notOldEnough = outboxRepository.deleteProcessedBefore(OffsetDateTime.now().minusDays(7))

        // THEN
        assertThat(notOldEnough).isZero
        assertThat(outboxRepository.findById(processedId)).isNotNull

        // WHEN
        val deleted = outboxRepository.deleteProcessedBefore(OffsetDateTime.now().plusDays(1))

        // THEN
        assertThat(deleted).isEqualTo(1)
        assertThat(outboxRepository.findById(processedId)).isNull()
        assertThat(outboxRepository.findById(pendingId)).isNotNull
        assertThat(outboxRepository.findById(invalidId)).isNotNull
    }
}
