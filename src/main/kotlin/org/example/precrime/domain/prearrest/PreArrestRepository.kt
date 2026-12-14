package org.example.precrime.domain.prearrest

import org.example.precrime.stereotype.Repository

@Repository
interface PreArrestRepository {
    fun findById(id: PreArrestId): PreArrest?

    fun create(preArrest: PreArrest)

    fun update(preArrest: PreArrest)

    fun findAll(): List<PreArrest>

    fun findAllArrested(): List<PreArrest>

    fun findAllPending(): List<PreArrest>
}
