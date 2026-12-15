package org.example.precrime.infrastructure.facade

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.example.precrime.infrastructure.facade.event.InboxCleanupJob
import org.example.precrime.infrastructure.facade.event.InboxCleanupProperties
import org.example.precrime.infrastructure.facade.event.InboxRepository
import org.junit.jupiter.api.Test
import org.springframework.transaction.PlatformTransactionManager
import java.time.OffsetDateTime

class InboxCleanupJobTest {
    private val transactionManager = mockk<PlatformTransactionManager>(relaxed = true)
    private val inboxRepository = mockk<InboxRepository>()
    private val properties = InboxCleanupProperties()
    private val job = InboxCleanupJob(transactionManager, inboxRepository, properties)

    @Test
    fun `should delete entries older than the default seven days`() {
        val now = OffsetDateTime.parse("2026-01-15T12:00:00Z")
        val cutoff = slot<OffsetDateTime>()
        every { inboxRepository.deleteProcessedBefore(capture(cutoff)) } returns 3

        val deleted = job.cleanup(now)

        assertThat(deleted).isEqualTo(3)
        assertThat(cutoff.captured).isEqualTo(now.minusDays(7))
        verify(exactly = 1) { inboxRepository.deleteProcessedBefore(any()) }
    }

    @Test
    fun `should use the configured retention period`() {
        val now = OffsetDateTime.parse("2026-01-15T12:00:00Z")
        properties.retentionDays = 30
        val cutoff = slot<OffsetDateTime>()
        every { inboxRepository.deleteProcessedBefore(capture(cutoff)) } returns 1

        job.cleanup(now)

        assertThat(cutoff.captured).isEqualTo(now.minusDays(30))
    }
}
