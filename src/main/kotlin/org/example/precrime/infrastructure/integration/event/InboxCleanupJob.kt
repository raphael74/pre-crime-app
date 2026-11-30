package org.example.precrime.infrastructure.integration.event

import org.example.precrime.infrastructure.facade.event.InboxRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.time.OffsetDateTime

@Component
class InboxCleanupJob(
    transactionManager: PlatformTransactionManager,
    private val inboxRepository: InboxRepository,
    private val properties: InboxCleanupProperties,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val transactionTemplate = TransactionTemplate(transactionManager)

    @Scheduled(cron = "\${precrime.inbox.cleanup.cron:0 0 3 * * *}")
    fun cleanupProcessedInboxEntries() {
        cleanup(OffsetDateTime.now())
    }

    fun cleanup(now: OffsetDateTime): Int {
        val cutoff = now.minusDays(properties.retentionDays)
        val deleted = transactionTemplate.execute { inboxRepository.deleteProcessedBefore(cutoff) }
        if (deleted > 0) {
            logger.info("Deleted $deleted processed inbox entries with processedAt before $cutoff")
        }
        return deleted
    }
}
