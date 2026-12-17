package org.example.precrime.architecture.testfixtures.invalidring.infrastructure

import org.example.precrime.stereotype.*

data class RingId(
    val value: String,
) : Identifier

@InfrastructureRing
object InfrastructureRingMarker

@Aggregate
class AggregateInInfrastructureRing(
    @Identity val id: RingId,
)

@DomainService
class DomainServiceInInfrastructureRing

@ApplicationService
class ApplicationServiceInInfrastructureRing

@InfrastructureService
class InfrastructureServiceInInfrastructureRing
