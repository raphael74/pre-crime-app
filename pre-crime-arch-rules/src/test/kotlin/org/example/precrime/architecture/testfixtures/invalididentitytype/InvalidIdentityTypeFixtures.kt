package org.example.precrime.architecture.testfixtures.invalididentitytype

import org.example.precrime.stereotype.Aggregate
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.Entity
import org.example.precrime.stereotype.Identity

@DomainRing
object DomainRingMarker

@Aggregate
class StringIdAggregate(
    @Identity val id: String,
)

@Entity
class StringIdEntity(
    @Identity val id: String,
)

@Aggregate
class StringMethodIdAggregate {
    @Identity
    fun id(): String = "x"
}
