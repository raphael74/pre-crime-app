package org.example.precrime.domain.audit

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.Identifier
import org.example.precrime.stereotype.Identity
import java.time.OffsetDateTime
import java.util.UUID

@AggregateRoot
data class AuditEntry(
    @Identity val id: AuditEntryId = AuditEntryId(),
    val eventType: String,
    val payload: String,
    val recordedAt: OffsetDateTime = OffsetDateTime.now(),
)

@JvmInline
value class AuditEntryId(
    val value: UUID = UUID.randomUUID(),
) : Identifier
