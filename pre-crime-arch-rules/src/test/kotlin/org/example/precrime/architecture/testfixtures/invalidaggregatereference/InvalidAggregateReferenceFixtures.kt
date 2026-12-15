package org.example.precrime.architecture.testfixtures.invalidaggregatereference

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.Entity
import org.example.precrime.stereotype.Identifiable
import org.example.precrime.stereotype.Identity

@DomainRing
object DomainRingMarker

@AggregateRoot
class ReferencedAggregate(
    @Identity val id: String,
)

@AggregateRoot
class DirectReferenceAggregate(
    @Identity val id: String,
    val referenced: ReferencedAggregate,
)

@AggregateRoot
class CollectionReferenceAggregate(
    @Identity val id: String,
    val referenced: List<ReferencedAggregate>,
)

@AggregateRoot
class NestedCollectionReferenceAggregate(
    @Identity val id: String,
    val referenced: List<List<ReferencedAggregate>>,
)

@AggregateRoot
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
