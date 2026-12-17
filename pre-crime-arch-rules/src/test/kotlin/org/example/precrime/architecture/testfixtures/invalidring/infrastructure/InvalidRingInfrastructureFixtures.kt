package org.example.precrime.architecture.testfixtures.invalidring.infrastructure

import org.example.precrime.stereotype.*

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
