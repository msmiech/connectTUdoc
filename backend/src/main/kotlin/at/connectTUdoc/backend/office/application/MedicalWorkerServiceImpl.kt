package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.common.application.UserNotAuthenticatedException
import at.connectTUdoc.backend.common.application.mapTo
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service

@Service
class MedicalWorkerServiceImpl(
    private val medicalWorkerRepository: MedicalWorkerRepository,
    private val modelMapper: ModelMapper
) : MedicalWorkerService {

    override fun findMedicalWorkerById(id: Long): MedicalWorkerDTO =
        modelMapper.mapTo(medicalWorkerRepository.findById(id).orElseThrow { notFound(id) })

    override fun findMedicalWorkerByUID(uid: String): MedicalWorkerDTO {
        val medicalWorker = medicalWorkerRepository.findMedicalWorkerByUidEquals(uid)
            ?: throw UserNotAuthenticatedException("Kein Benutzer verzeichnet mit der uid $uid !")
        return modelMapper.mapTo(medicalWorker)
    }

    private fun notFound(id: Long) = ResourceNotFoundException("Kein medical worker gefunden mit der id: $id")
}
