package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.helper.CurrentUser
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.service.PatientService
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service

@Service
class PatientServiceImpl(
    private val patientRepository: PatientRepository,
    private val modelMapper: ModelMapper
) : PatientService {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun existsByUid(uid: String): Boolean = patientRepository.existsByUid(uid)

    override fun findPatientByUid(uid: String): PatientDTO {
        val patient = patientRepository.findPatientByUid(uid)
            ?: throw ResourceNotFoundException("Kein Patient mit der ID: $uid gespeichert.")
        return modelMapper.mapTo(patient)
    }

    override fun createOrUpdatePatient(patient: PatientDTO?): PatientDTO {
        requireNotNull(patient) { "Patient muss existieren!" }
        return modelMapper.mapTo(patientRepository.save(modelMapper.mapTo<Patient>(patient)))
    }

    override fun retrieveCurrentPatient(user: CurrentUser): PatientDTO {
        if (existsByUid(user.uid)) {
            return findPatientByUid(user.uid)
        }
        log.info("First visit, creating the patient")
        val names = user.name.orEmpty().split(" ", limit = 2)
        val newPatient = PatientDTO().apply {
            uid = user.uid
            eMail = user.email
            svnr = ""
            preTitle = ""
            posTitle = ""
            firstName = names[0]
            lastName = names.getOrNull(1)
        }
        return try {
            createOrUpdatePatient(newPatient)
        } catch (e: DataIntegrityViolationException) {
            // Another request of the same user was faster
            if (existsByUid(user.uid)) findPatientByUid(user.uid) else throw e
        }
    }

    override fun deletePatientByUid(uid: String) = patientRepository.deletePatientByUid(uid)
}
