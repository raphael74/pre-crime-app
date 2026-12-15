package org.example.precrime.infrastructure.integration.template

import org.example.precrime.domain.perpetrator.PerpetratorRepository
import org.example.precrime.domain.preapology.Compensation
import org.example.precrime.domain.preapology.PreApologyLetterService
import org.example.precrime.domain.prearrest.PreArrestId
import org.example.precrime.domain.prearrest.PreArrestRepository
import org.example.precrime.domain.vision.VisionRepository
import org.example.precrime.stereotype.InfrastructureService
import org.springframework.stereotype.Service
import org.thymeleaf.context.Context
import org.thymeleaf.spring6.SpringTemplateEngine
import java.time.format.DateTimeFormatter

@InfrastructureService
@Service
class ThymeleafPreApologyLetterService(
    private val springTemplateEngine: SpringTemplateEngine,
    private val preArrestRepository: PreArrestRepository,
    private val visionRepository: VisionRepository,
    private val perpetratorRepository: PerpetratorRepository,
) : PreApologyLetterService {
    override fun generateLetterText(
        preArrestId: PreArrestId,
        compensation: Compensation,
    ): String {
        val preArrest =
            preArrestRepository.findById(preArrestId)
                ?: error("PreArrest $preArrestId not found")
        val perpetrator =
            perpetratorRepository.findById(preArrest.perpetratorId)
                ?: error("Perpetrator ${preArrest.perpetratorId} not found")
        val vision =
            visionRepository.findById(preArrest.visionId)
                ?: error("Vision ${preArrest.visionId} not found")

        val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        val context =
            Context().apply {
                setVariable("perpetratorName", perpetrator.fullName)
                setVariable("foreseenAt", vision.foreseenAt.format(dateTimeFormatter))
                setVariable("crimeType", vision.crimeType.value)
                setVariable("jetpackFuelDeduction", compensation.jetpackFuelDeduction)
                setVariable("haloRentalFee", compensation.haloRentalFee)
                setVariable("netPayout", compensation.netPayout)
            }
        return springTemplateEngine.process("apology-letter-en.txt", context)
    }
}
