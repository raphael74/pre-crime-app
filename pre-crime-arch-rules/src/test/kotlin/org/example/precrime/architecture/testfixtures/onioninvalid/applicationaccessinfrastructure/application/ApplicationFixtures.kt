package org.example.precrime.architecture.testfixtures.onioninvalid.applicationaccessinfrastructure.application

import org.example.precrime.architecture.testfixtures.onioninvalid.applicationaccessinfrastructure.infrastructure.InfrastructureClass
import org.example.precrime.stereotype.ApplicationRing

@ApplicationRing
object ApplicationRingMarker

class ApplicationClass(
    val infrastructure: InfrastructureClass,
)
