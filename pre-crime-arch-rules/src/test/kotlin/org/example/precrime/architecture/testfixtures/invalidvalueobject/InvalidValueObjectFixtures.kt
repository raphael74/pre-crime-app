package org.example.precrime.architecture.testfixtures.invalidvalueobject

import org.example.precrime.stereotype.*

@DomainRing
object DomainRingMarker

data class RefId(
    val value: String,
) : Identifier

@Aggregate
class ReferencedAggregate(
    @Identity val id: RefId,
)

@Entity
class ReferencedEntity(
    @Identity val id: RefId,
)

class PlainIdentifiable(
    val key: String,
) : Identifiable<String> {
    override fun getId(): String = key
}

@ValueObject
data class ValueObjectReferencingAggregate(
    val aggregate: ReferencedAggregate,
)

@ValueObject
data class ValueObjectReferencingEntity(
    val entity: ReferencedEntity,
)

@ValueObject
data class ValueObjectReferencingIdentifiable(
    val target: PlainIdentifiable,
)

class IdentifierReferencingAggregate(
    val aggregate: ReferencedAggregate,
) : Identifier
