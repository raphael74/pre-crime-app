package org.example.precrime.architecture.testfixtures.invalidring.unmarked

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.Identifier
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.InfrastructureService

data class RingId(
    val value: String,
) : Identifier

// No ring marker in this package or any parent package: stereotyped types here belong to no ring.
@Aggregate
class AggregateWithoutRing(
    @Identity val id: RingId,
)

@ApplicationService
class ApplicationServiceWithoutRing

@InfrastructureService
class InfrastructureServiceWithoutRing
