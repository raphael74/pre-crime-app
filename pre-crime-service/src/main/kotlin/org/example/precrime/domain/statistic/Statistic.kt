package org.example.precrime.domain.statistic

import org.example.precrime.domain.AggregateVersion
import org.example.precrime.stereotype.AggregateRoot
import org.example.precrime.stereotype.Identifier
import org.example.precrime.stereotype.Identity
import java.util.UUID

@AggregateRoot
class Statistic(
    @Identity val id: StatisticId = StatisticId(),
    var version: AggregateVersion = AggregateVersion(),
    var totalCrimesPrevented: Int = 0,
) {
    fun recordPrevention() {
        this.totalCrimesPrevented++
    }
}

@JvmInline
value class StatisticId(
    val value: UUID = UUID.randomUUID(),
) : Identifier
