package org.example.precrime.architecture.testfixtures.ringvalid.domain.sub

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.Identity

// No marker of its own: covered by the @DomainRing marker in the parent (domain) package.
@AggregateRoot
class ValidRingSubAggregate(
    @Identity val id: String,
)
