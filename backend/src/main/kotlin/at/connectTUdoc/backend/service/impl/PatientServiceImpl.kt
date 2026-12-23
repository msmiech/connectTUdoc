package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.service.FirebaseService
import at.connectTUdoc.backend.service.PatientService
import com.google.firebase.FirebaseException
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class PatientServiceImpl : PatientService {

    private val log = LoggerFactory.getLogger(javaClass)

    @Autowired
    private lateinit var firebaseService: FirebaseService

    @Autowired
    private lateinit var patientRepository: PatientRepository

    @Autowired
    private lateinit var modelMapper: ModelMapper

    override fun existsByUid(uid: String): Boolean = patientRepository.existsByUid(uid)

    override fun findPatientByUid(uid: String): PatientDTO {
        val patient = patientRepository.findPatientByUid(uid)
            ?: throw ResourceNotFoundException("Kein Patient mit der ID: $uid gespeichert.")
        return modelMapper.mapTo(patient)
    }

    override fun findPatientById(id: Long): PatientDTO? =
        patientRepository.findById(id).map { modelMapper.mapTo<PatientDTO>(it) }.orElse(null)

    override fun createOrUpdatePatient(patient: PatientDTO?): PatientDTO {
        requireNotNull(patient) { "Patient muss existieren!" }
        return modelMapper.mapTo(patientRepository.save(modelMapper.mapTo<Patient>(patient)))
    }

    @Throws(FirebaseException::class)
    override fun retrieveCurrentPatient(uid: String): PatientDTO {
        if (existsByUid(uid)) {
            return findPatientByUid(uid)
        }
        log.info("First visit, creating the patient")
        val user = firebaseService.getUserByUid(uid)
        val names = user.displayName.split(" ", limit = 2)
        return createOrUpdatePatient(PatientDTO().apply {
            this.uid = uid
            eMail = user.email
            svnr = ""
            preTitle = ""
            posTitle = ""
            firstName = names[0]
            lastName = names.getOrNull(1)
        })
    }

    override fun deletePatientByUid(uid: String) = patientRepository.deletePatientByUid(uid)
}
