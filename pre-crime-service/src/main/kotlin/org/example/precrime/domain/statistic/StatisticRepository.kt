package org.example.precrime.domain.statistic

import org.example.precrime.stereotype.Repository

@Repository
interface StatisticRepository {
    fun findById(id: StatisticId): Statistic?

    fun update(statistic: Statistic)

    fun findSingleton(): Statistic
}
