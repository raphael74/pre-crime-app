package org.example.precrime.architecture.testfixtures.valid

import org.example.precrime.stereotype.*

@DomainRing
object DomainRingMarker

data class ValidId(
    val value: String,
) : Identifier

data class OtherValidId(
    val value: String,
) : Identifier

@Aggregate
class ValidAggregate(
    @Identity val identifier: ValidId,
    val otherId: OtherValidId,
    val otherIds: List<OtherValidId>,
    val name: String,
) : Identifiable<ValidId> {
    override fun getId(): ValidId = identifier
}

@Aggregate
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
    val key: ValidId,
) {
    @Identity
    fun identityKey(): ValidId = key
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
