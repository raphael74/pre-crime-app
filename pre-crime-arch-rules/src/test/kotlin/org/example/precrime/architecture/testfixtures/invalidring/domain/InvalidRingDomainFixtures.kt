package org.example.precrime.architecture.testfixtures.invalidring.domain

import org.example.precrime.stereotype.*

data class RingId(
    val value: String,
) : Identifier

@DomainRing
object DomainRingMarker

@ApplicationService
class ApplicationServiceInDomainRing

// A type-level ring annotation takes precedence over the package marker, so this aggregate
// ends up in the application ring despite living in the domain package.
@ApplicationRing
@Aggregate
class TypeLevelMisplacedAggregate(
    @Identity val id: RingId,
)
