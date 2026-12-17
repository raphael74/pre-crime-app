package org.example.precrime.architecture.testfixtures.invalidaggregatereference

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

@Aggregate
class DirectReferenceAggregate(
    @Identity val id: RefId,
    val referenced: ReferencedAggregate,
)

@Aggregate
class CollectionReferenceAggregate(
    @Identity val id: RefId,
    val referenced: List<ReferencedAggregate>,
)

@Aggregate
class NestedCollectionReferenceAggregate(
    @Identity val id: RefId,
    val referenced: List<List<ReferencedAggregate>>,
)

@Aggregate
class MapReferenceAggregate(
    @Identity val id: RefId,
    val referencedByName: Map<String, ReferencedAggregate>,
)

@Entity
class EntityReferencingAggregate(
    @Identity val id: RefId,
    val referenced: ReferencedAggregate,
)

class PlainIdentifiableReferencingAggregate(
    val referenced: ReferencedAggregate,
) : Identifiable<RefId> {
    override fun getId(): RefId = referenced.id
}
