package org.example.precrime.architecture.testfixtures.invalidaggregatereference

import org.example.precrime.stereotype.*

@DomainRing
object DomainRingMarker

@Aggregate
class ReferencedAggregate(
    @Identity val id: String,
)

@Aggregate
class DirectReferenceAggregate(
    @Identity val id: String,
    val referenced: ReferencedAggregate,
)

@Aggregate
class CollectionReferenceAggregate(
    @Identity val id: String,
    val referenced: List<ReferencedAggregate>,
)

@Aggregate
class NestedCollectionReferenceAggregate(
    @Identity val id: String,
    val referenced: List<List<ReferencedAggregate>>,
)

@Aggregate
class MapReferenceAggregate(
    @Identity val id: String,
    val referencedByName: Map<String, ReferencedAggregate>,
)

@Entity
class EntityReferencingAggregate(
    @Identity val id: String,
    val referenced: ReferencedAggregate,
)

class PlainIdentifiableReferencingAggregate(
    val referenced: ReferencedAggregate,
) : Identifiable<String> {
    override fun getId(): String = referenced.id
}
