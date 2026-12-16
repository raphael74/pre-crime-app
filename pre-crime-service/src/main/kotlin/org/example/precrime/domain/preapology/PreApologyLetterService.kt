package org.example.precrime.domain.preapology

import org.example.precrime.domain.prearrest.PreArrestId
import org.example.precrime.stereotype.InfrastructureService

@InfrastructureService
interface PreApologyLetterService {
    fun generateLetterText(
        preArrestId: PreArrestId,
        compensation: Compensation,
    ): String
}
