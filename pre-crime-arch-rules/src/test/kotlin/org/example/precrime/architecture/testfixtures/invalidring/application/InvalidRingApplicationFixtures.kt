package org.example.precrime.architecture.testfixtures.invalidring.application

import org.example.precrime.stereotype.*

@ApplicationRing
object ApplicationRingMarker

@Aggregate
class AggregateInApplicationRing(
    @Identity val id: String,
)

@Entity
class EntityInApplicationRing(
    @Identity val id: String,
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
