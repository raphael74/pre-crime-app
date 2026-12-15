package org.example.precrime.architecture.testfixtures.invalididentity

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.Entity

@DomainRing
object DomainRingMarker

@Aggregate
class NoIdentityAggregate(
    val name: String,
)

@Entity
class NoIdentityEntity(
    val name: String,
)
