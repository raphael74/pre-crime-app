package org.example.precrime.architecture.testfixtures.ringvalid.domain.sub

import org.example.precrime.architecture.testfixtures.ringvalid.domain.ValidRingId
import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.Identity

// No marker of its own: covered by the @DomainRing marker in the parent (domain) package.
@Aggregate
class ValidRingSubAggregate(
    @Identity val id: ValidRingId,
)
