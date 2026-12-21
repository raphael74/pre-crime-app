package org.example.precrime.infrastructure.integration.persistence

import org.example.precrime.infrastructure.integration.event.outbox.Outbox
import org.example.precrime.infrastructure.integration.event.outbox.OutboxId
import org.example.precrime.infrastructure.integration.event.outbox.OutboxRepository
import org.example.precrime.infrastructure.integration.event.outbox.OutboxState
import org.example.precrime.infrastructure.integration.persistence.jooq.tables.references.OUTBOX
import org.jooq.DSLContext
import org.jooq.JSON
import org.jooq.Record
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.time.OffsetDateTime

@Component
class JooqOutboxRepository(
    private val dsl: DSLContext,
    private val objectMapper: ObjectMapper,
) : OutboxRepository {
    @Transactional(propagation = Propagation.MANDATORY)
    override fun create(event: Any): OutboxId {
        val id = OutboxId()
        dsl
            .insertInto(OUTBOX)
            .set(OUTBOX.ID, id)
            .set(OUTBOX.CREATED_AT, OffsetDateTime.now())
            .set(OUTBOX.EVENT_CLASS, event::class.java.name)
            .set(OUTBOX.EVENT, JSON.json(objectMapper.writeValueAsString(event)))
            .set(OUTBOX.STATUS, OutboxState.PENDING)
            .execute()
        return id
    }

    override fun findById(id: OutboxId): Outbox? =
        dsl
            .select(OUTBOX.ID, OUTBOX.EVENT_CLASS, OUTBOX.EVENT, OUTBOX.STATUS)
            .from(OUTBOX)
            .where(OUTBOX.ID.eq(id))
            .fetchOne()
            ?.toOutboxRecord()

    override fun findPendingForUpdate(): List<Outbox> {
        // Use pessimistic locking
        return dsl
            .select(OUTBOX.ID, OUTBOX.EVENT_CLASS, OUTBOX.EVENT, OUTBOX.STATUS)
            .from(OUTBOX)
            .where(OUTBOX.STATUS.eq(OutboxState.PENDING))
            .forUpdate()
            .skipLocked()
            .fetch()
            .map { it.toOutboxRecord() }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    override fun markAsProcessed(id: OutboxId) {
        dsl
            .update(OUTBOX)
            .set(OUTBOX.STATUS, OutboxState.PROCESSED)
            .set(OUTBOX.PROCESSED_AT, OffsetDateTime.now())
            .where(OUTBOX.ID.eq(id))
            .execute()
    }

    @Transactional(propagation = Propagation.MANDATORY)
    override fun markAsInvalid(id: OutboxId) {
        dsl
            .update(OUTBOX)
            .set(OUTBOX.STATUS, OutboxState.INVALID)
            .set(OUTBOX.PROCESSED_AT, OffsetDateTime.now())
            .where(OUTBOX.ID.eq(id))
            .execute()
    }

    @Transactional(propagation = Propagation.MANDATORY)
    override fun deleteProcessedBefore(cutoff: OffsetDateTime): Int =
        dsl
            .deleteFrom(OUTBOX)
            .where(OUTBOX.STATUS.eq(OutboxState.PROCESSED))
            .and(OUTBOX.PROCESSED_AT.isNotNull)
            .and(OUTBOX.PROCESSED_AT.lt(cutoff))
            .execute()

    private fun Record.toOutboxRecord() =
        Outbox(
            id = get(OUTBOX.ID)!!,
            event = convertToEvent(get(OUTBOX.EVENT)!!.data(), Class.forName(get(OUTBOX.EVENT_CLASS)!!)),
            status = get(OUTBOX.STATUS)!!,
        )

    private fun convertToEvent(
        json: String,
        clazz: Class<*>,
    ): Any = objectMapper.readValue(json, clazz)
}
