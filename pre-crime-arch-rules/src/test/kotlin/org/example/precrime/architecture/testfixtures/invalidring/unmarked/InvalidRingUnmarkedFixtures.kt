package org.example.precrime.architecture.testfixtures.invalidring.unmarked

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.ApplicationService
import org.example.precrime.stereotype.Identity

// No ring marker in this package or any parent package: stereotyped types here belong to no ring.
@AggregateRoot
class AggregateWithoutRing(
    @Identity val id: String,
)

@ApplicationService
class ApplicationServiceWithoutRing
