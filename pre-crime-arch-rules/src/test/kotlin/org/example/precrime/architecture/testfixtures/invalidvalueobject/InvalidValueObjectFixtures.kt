package org.example.precrime.architecture.testfixtures.invalidvalueobject

import org.example.precrime.stereotype.*

@DomainRing
object DomainRingMarker

@Aggregate
class ReferencedAggregate(
    @Identity val id: String,
)

@Entity
class ReferencedEntity(
    @Identity val id: String,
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
