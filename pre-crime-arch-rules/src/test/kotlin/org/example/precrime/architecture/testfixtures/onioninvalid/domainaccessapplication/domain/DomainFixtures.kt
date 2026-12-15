package org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessapplication.domain

import org.example.precrime.architecture.testfixtures.onioninvalid.domainaccessapplication.application.ApplicationClass
import org.example.precrime.stereotype.DomainRing

@DomainRing
object DomainRingMarker

class DomainClass(
    val application: ApplicationClass,
)
