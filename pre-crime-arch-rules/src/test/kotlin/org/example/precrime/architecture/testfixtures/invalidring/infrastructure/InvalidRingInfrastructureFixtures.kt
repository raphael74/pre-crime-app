package org.example.precrime.architecture.testfixtures.invalidring.infrastructure

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.DomainService
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.InfrastructureRing

@InfrastructureRing
object InfrastructureRingMarker

@AggregateRoot
class AggregateInInfrastructureRing(
    @Identity val id: String,
)

@DomainService
class DomainServiceInInfrastructureRing

@ApplicationService
class ApplicationServiceInInfrastructureRing
