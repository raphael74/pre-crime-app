package org.example.precrime.architecture.testfixtures.invalididentity

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.Entity

@AggregateRoot
class NoIdentityAggregate(
    val name: String,
)

@Entity
class NoIdentityEntity(
    val name: String,
)
