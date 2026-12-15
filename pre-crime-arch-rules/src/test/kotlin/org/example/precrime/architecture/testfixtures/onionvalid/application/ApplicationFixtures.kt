package org.example.precrime.architecture.testfixtures.onionvalid.application

import org.example.precrime.architecture.testfixtures.onionvalid.domain.DomainModel
import org.example.precrime.stereotype.ApplicationRing

@ApplicationRing
object ApplicationRingMarker

class ApplicationService(
    val model: DomainModel,
)
