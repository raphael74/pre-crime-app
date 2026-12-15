package org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessinfrastructure.domain

import org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessinfrastructure.infrastructure.InfrastructureClass
import org.example.precrime.stereotype.DomainRing

@DomainRing
object DomainRingMarker

class DomainClass(
    val infrastructure: InfrastructureClass,
)
