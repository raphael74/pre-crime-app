package org.example.precrime.architecture.testfixtures.invalidring.infrastructure

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.DomainService
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.InfrastructureRing
import org.example.precrime.stereotype.InfrastructureService

@InfrastructureRing
object InfrastructureRingMarker

@Aggregate
class AggregateInInfrastructureRing(
    @Identity val id: String,
)

@DomainService
class DomainServiceInInfrastructureRing

@ApplicationService
class ApplicationServiceInInfrastructureRing

@InfrastructureService
class InfrastructureServiceInInfrastructureRing
