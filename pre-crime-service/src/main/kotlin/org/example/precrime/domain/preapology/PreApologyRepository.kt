package org.example.precrime.domain.preapology

import org.example.precrime.stereotype.Repository

@Repository
interface PreApologyRepository {
    fun create(apology: PreApology)

    fun findById(id: PreApologyId): PreApology?

    fun findAll(): List<PreApology>
}
