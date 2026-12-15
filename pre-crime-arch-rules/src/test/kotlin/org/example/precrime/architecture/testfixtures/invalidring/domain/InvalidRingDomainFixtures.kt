package org.example.precrime.architecture.testfixtures.invalidring.domain

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.ApplicationRing
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.InfrastructureService

@DomainRing
object DomainRingMarker

@ApplicationService
class ApplicationServiceInDomainRing

@InfrastructureService
class InfrastructureServiceInDomainRing

// A type-level ring annotation takes precedence over the package marker, so this aggregate
// ends up in the application ring despite living in the domain package.
@ApplicationRing
@Aggregate
class TypeLevelMisplacedAggregate(
    @Identity val id: String,
)
