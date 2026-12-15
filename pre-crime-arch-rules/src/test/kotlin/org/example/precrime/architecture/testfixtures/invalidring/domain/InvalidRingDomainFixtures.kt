package org.example.precrime.architecture.testfixtures.invalidring.domain

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.ApplicationRing
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.Identity

@DomainRing
object DomainRingMarker

@ApplicationService
class ApplicationServiceInDomainRing

// A type-level ring annotation takes precedence over the package marker, so this aggregate
// ends up in the application ring despite living in the domain package.
@ApplicationRing
@AggregateRoot
class TypeLevelMisplacedAggregate(
    @Identity val id: String,
)
