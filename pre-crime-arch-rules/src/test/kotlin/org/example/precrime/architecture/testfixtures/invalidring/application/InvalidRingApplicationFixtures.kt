package org.example.precrime.architecture.testfixtures.invalidring.application

import org.example.precrime.stereotype.*

data class RingId(
    val value: String,
) : Identifier

@ApplicationRing
object ApplicationRingMarker

@Aggregate
class AggregateInApplicationRing(
    @Identity val id: RingId,
)

@Entity
class EntityInApplicationRing(
    @Identity val id: RingId,
)

@ValueObject
data class ValueObjectInApplicationRing(
    val value: String,
)

@DomainEvent
class DomainEventInApplicationRing(
    val name: String,
)

@Externalized
@DomainEvent
class ExternalizedEventInApplicationRing(
    val name: String,
)

@Repository
interface RepositoryInApplicationRing

@Factory
object FactoryInApplicationRing

@DomainService
class DomainServiceInApplicationRing

@InfrastructureService
class InfrastructureServiceInApplicationRing
