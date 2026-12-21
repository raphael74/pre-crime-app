package org.example.precrime.infrastructure.facade.event.inbox

import java.time.OffsetDateTime
import java.util.*

interface InboxRepository {
    fun insertIfNotExists(
        id: UUID,
        consumerGroup: String,
    ): Boolean

    fun deleteProcessedBefore(cutoff: OffsetDateTime): Int
}
