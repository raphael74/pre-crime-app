package org.example.precrime.architecture.testfixtures.onioninvalid.typelevelprecedence.domain

import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.InfrastructureRing

@DomainRing
object DomainRingMarker

@InfrastructureRing
class MisplacedInfrastructureType(
    val name: String,
)

class DomainClassReferencingMisplacedType(
    val target: MisplacedInfrastructureType,
)
