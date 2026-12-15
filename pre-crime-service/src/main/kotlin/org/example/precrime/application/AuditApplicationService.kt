package org.example.precrime.application

import org.example.precrime.domain.audit.AuditEntry
import org.example.precrime.domain.audit.AuditEntryRepository
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.DomainEventHandler
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@ApplicationService
@Service
@Transactional
class AuditApplicationService(
    private val auditEntryRepository: AuditEntryRepository,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @DomainEventHandler
    fun logEvent(
        eventType: String,
        payload: String,
    ) {
        logger.info("[Audit] Logging $eventType")
        val entry = AuditEntry(eventType = eventType, payload = payload)
        auditEntryRepository.create(entry)
    }

    @Transactional(readOnly = true)
    fun getAuditLogs(): List<AuditEntry> = auditEntryRepository.findAll()
}
