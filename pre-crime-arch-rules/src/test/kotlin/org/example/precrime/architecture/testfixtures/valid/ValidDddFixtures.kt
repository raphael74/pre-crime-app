package org.example.precrime.architecture.testfixtures.valid

import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.Association
import org.example.precrime.stereotype.DomainRing
import org.example.precrime.stereotype.Entity
import org.example.precrime.stereotype.Identifiable
import org.example.precrime.stereotype.Identifier
import org.example.precrime.stereotype.Identity
import org.example.precrime.stereotype.ValueObject

@DomainRing
object DomainRingMarker

data class ValidId(
    val value: String,
) : Identifier

data class OtherValidId(
    val value: String,
) : Identifier

@AggregateRoot
class ValidAggregate(
    @Identity val identifier: ValidId,
    val otherId: OtherValidId,
    val otherIds: List<OtherValidId>,
    val name: String,
) : Identifiable<ValidId> {
    override fun getId(): ValidId = identifier
}

@AggregateRoot
class ValidAggregateWithAssociation(
    @Identity val id: ValidId,
    @Association(aggregateType = ValidAggregate::class) val otherId: OtherValidId,
)

@Entity
class ValidEntity(
    @Identity val id: ValidId,
    val aggregateId: OtherValidId,
)

@Entity
class MethodIdentityEntity(
    val key: String,
) {
    @Identity
    fun identityKey(): String = key
}

@ValueObject
data class ValidValueObject(
    val amount: Int,
    val label: String,
)

@ValueObject
data class ValueObjectHoldingIdentifier(
    val ownerId: ValidId,
)
