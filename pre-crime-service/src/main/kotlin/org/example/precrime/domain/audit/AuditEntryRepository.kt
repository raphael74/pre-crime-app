package org.example.precrime.domain.audit

import org.example.precrime.stereotype.Repository

@Repository
interface AuditEntryRepository {
    fun create(auditEntry: AuditEntry)

    fun findAll(): List<AuditEntry>
}
