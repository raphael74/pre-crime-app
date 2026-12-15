package org.example.precrime.architecture.testfixtures.onionvalid.infrastructure

import org.example.precrime.architecture.testfixtures.onionvalid.application.ApplicationService
import org.example.precrime.architecture.testfixtures.onionvalid.domain.DomainModel
import org.example.precrime.stereotype.InfrastructureRing

@InfrastructureRing
object InfrastructureRingMarker

class InfrastructureAdapter(
    val service: ApplicationService,
    val model: DomainModel,
)
