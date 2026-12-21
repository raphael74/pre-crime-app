package org.example.precrime.infrastructure.integration.event.outbox

import java.time.OffsetDateTime

interface OutboxRepository {
    fun create(event: Any): OutboxId

    fun findById(id: OutboxId): Outbox?

    fun findPendingForUpdate(): List<Outbox>

    fun markAsProcessed(id: OutboxId)

    fun markAsInvalid(id: OutboxId)

    fun deleteProcessedBefore(cutoff: OffsetDateTime): Int
}
