package org.example.precrime.infrastructure.integration.event.outbox

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import java.time.OffsetDateTime

@Component
class OutboxCleanupJob(
    transactionManager: PlatformTransactionManager,
    private val outboxRepository: OutboxRepository,
    private val properties: OutboxCleanupProperties,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val transactionTemplate = TransactionTemplate(transactionManager)

    @Scheduled(cron = "\${precrime.outbox.cleanup.cron:0 0 3 * * *}")
    fun cleanupProcessedOutboxEntries() {
        cleanup(OffsetDateTime.now())
    }

    fun cleanup(now: OffsetDateTime): Int {
        val cutoff = now.minusDays(properties.retentionDays)
        val deleted = transactionTemplate.execute { outboxRepository.deleteProcessedBefore(cutoff) }
        if (deleted > 0) {
            logger.info("Deleted $deleted processed outbox entries with processedAt before $cutoff")
        }
        return deleted
    }
}
