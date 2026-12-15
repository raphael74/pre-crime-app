package org.example.precrime.architecture.testfixtures.invalidring.application

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.ApplicationRing
import org.example.precrime.stereotype.DomainEvent
import org.example.precrime.stereotype.DomainService
import org.example.precrime.stereotype.Entity
import org.example.precrime.stereotype.Externalized
import org.example.precrime.stereotype.Factory
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.InfrastructureService
import org.example.precrime.stereotype.Repository
import org.example.precrime.stereotype.ValueObject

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
