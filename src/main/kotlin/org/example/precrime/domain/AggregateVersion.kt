package org.example.precrime.domain

import org.example.precrime.stereotype.ValueObject

@ValueObject
@JvmInline
value class AggregateVersion(
    val value: Long = 0,
) {
    fun increment(): AggregateVersion = AggregateVersion(value + 1)
}
