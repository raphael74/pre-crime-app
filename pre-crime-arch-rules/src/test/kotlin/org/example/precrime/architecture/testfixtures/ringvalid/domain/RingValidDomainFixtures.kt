package org.example.precrime.architecture.testfixtures.ringvalid.domain

import org.example.precrime.stereotype.*

@DomainRing
object DomainRingMarker

@Aggregate
class ValidRingAggregate(
    @Identity val id: String,
)

@Entity
class ValidRingEntity(
    @Identity val id: String,
)

@ValueObject
data class ValidRingValueObject(
    val value: String,
)

@DomainEvent
class ValidRingDomainEvent(
    val name: String,
)

@Externalized
@DomainEvent
class ValidRingExternalizedEvent(
    val name: String,
)

@Repository
interface ValidRingRepository

@Factory
object ValidRingFactory {
    fun create(): ValidRingAggregate = ValidRingAggregate("valid")
}

@DomainService
class ValidRingDomainService

@InfrastructureService
interface ValidRingInfrastructureService
