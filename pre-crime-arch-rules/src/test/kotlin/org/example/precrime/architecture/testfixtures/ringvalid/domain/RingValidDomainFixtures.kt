package org.example.precrime.architecture.testfixtures.ringvalid.domain

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.DomainEvent
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.DomainService
import org.example.precrime.stereotype.Entity
import org.example.precrime.stereotype.Externalized
import org.example.precrime.stereotype.Factory
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.InfrastructureService
import org.example.precrime.stereotype.Repository
import org.example.precrime.stereotype.ValueObject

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
