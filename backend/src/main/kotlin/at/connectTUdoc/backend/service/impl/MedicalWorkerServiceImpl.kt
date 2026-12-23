package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.MedicalWorkerRepository
import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.exception.UserNotAuthenticatedException
import at.connectTUdoc.backend.model.MedicalWorker
import at.connectTUdoc.backend.service.MedicalWorkerService
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class MedicalWorkerServiceImpl : MedicalWorkerService {

    @Autowired
    private lateinit var medicalWorkerRepository: MedicalWorkerRepository

    @Autowired
    private lateinit var modelMapper: ModelMapper

    override fun findMedicalWorkerById(id: Long): MedicalWorkerDTO =
        modelMapper.mapTo(medicalWorkerRepository.findById(id).orElseThrow { notFound(id) })

    override fun createMedicalWorker(medicalWorker: MedicalWorkerDTO): MedicalWorkerDTO =
        modelMapper.mapTo(medicalWorkerRepository.save(modelMapper.mapTo<MedicalWorker>(medicalWorker)))

    override fun deleteMedicalWorker(id: Long) {
        if (!medicalWorkerRepository.existsById(id)) {
            throw notFound(id)
        }
        medicalWorkerRepository.deleteById(id)
    }

    override fun updateMedicalWorker(medicalWorker: MedicalWorkerDTO): MedicalWorkerDTO =
        createMedicalWorker(MedicalWorkerDTO().apply {
            preTitle = medicalWorker.preTitle
            posTitle = medicalWorker.posTitle
            lastName = medicalWorker.lastName
            firstName = medicalWorker.firstName
            specialities = medicalWorker.specialities
            type = medicalWorker.type
            eMail = medicalWorker.eMail
        })

    override fun findAllMedicalWorkers(): List<MedicalWorkerDTO> = modelMapper.mapAll(medicalWorkerRepository.findAll())

    override fun findMedicalWorkerByUID(uid: String): MedicalWorkerDTO {
        val medicalWorker = medicalWorkerRepository.findMedicalWorkerByUidEquals(uid)
            ?: throw UserNotAuthenticatedException("Kein Benutzer verzeichnet mit der uid $uid !")
        return modelMapper.mapTo(medicalWorker)
    }

    private fun notFound(id: Long) = ResourceNotFoundException("Kein medical worker gefunden mit der id: $id")
}
