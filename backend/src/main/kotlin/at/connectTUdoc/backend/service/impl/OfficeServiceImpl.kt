package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.AppointmentRepository
import at.connectTUdoc.backend.dao.ChatThreadRepository
import at.connectTUdoc.backend.dao.MedicalWorkerRepository
import at.connectTUdoc.backend.dao.OfficeRepository
import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.dao.SpecialityRepository
import at.connectTUdoc.backend.dto.AppointmentDTO
import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.dto.RegistrationCodeDTO
import at.connectTUdoc.backend.exception.InvalidRegistrationCodeException
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.model.Office
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.service.OfficeService
import jakarta.transaction.Transactional
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class OfficeServiceImpl() : OfficeService {

    @Autowired
    private lateinit var medicalWorkerRepository: MedicalWorkerRepository

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    @Autowired
    private lateinit var specialityRepository: SpecialityRepository

    @Autowired
    private lateinit var modelMapper: ModelMapper

    @Autowired
    private lateinit var appointmentRepository: AppointmentRepository

    @Autowired
    private lateinit var patientRepository: PatientRepository

    @Autowired
    private lateinit var chatThreadRepository: ChatThreadRepository

    private var registrationCodes = ConcurrentHashMap<Long, RegistrationCodeDTO>()

    constructor(registrationCodes: ConcurrentHashMap<Long, RegistrationCodeDTO>) : this() {
        this.registrationCodes = registrationCodes
    }

    override fun findAllOffices(): List<OfficeDTO> = modelMapper.mapAll(officeRepository.findAll())

    override fun findOfficesByName(name: String): List<OfficeDTO> = modelMapper.mapAll(officeRepository.findOfficesByName(name))

    override fun findOfficeById(id: Long): OfficeDTO =
        modelMapper.mapTo(officeRepository.findById(id).orElseThrow { ResourceNotFoundException("Es wurde keine Praxis mit der id: $id gefunden.") })

    override fun createOffice(office: OfficeDTO?): OfficeDTO = save(requireNotNull(office))

    override fun deleteOfficeById(id: Long) {
        if (!officeRepository.existsById(id)) {
            throw ResourceNotFoundException("Es wurde keine Praxis mit der id: $id gefunden.")
        }
        officeRepository.deleteById(id)
    }

    override fun updateOffice(office: OfficeDTO): OfficeDTO {
        val stored = appointmentRepository.findAppointmentsByOffice(modelMapper.mapTo(office))
        office.appointments = modelMapper.mapAll<AppointmentDTO>(stored).toMutableList()
        return save(office)
    }

    private fun save(office: OfficeDTO): OfficeDTO = modelMapper.mapTo(officeRepository.save(modelMapper.mapTo<Office>(office)))

    override fun deleteAllOffices() = officeRepository.deleteAll()

    override fun findOfficeByMedicalWorker(medicalWorker: MedicalWorkerDTO): OfficeDTO {
        val office = officeRepository.findOfficeByOfficeWorkersContaining(modelMapper.mapTo(medicalWorker))
            .orElseThrow { ResourceNotFoundException("Es wurde kein Angestellter mit der uid uid: ${medicalWorker.uid} gefunden.") }
        return modelMapper.mapTo(office)
    }

    override fun getOfficesByPatient(patient: PatientDTO?): List<OfficeDTO> {
        requireNotNull(patient) { "Patient muss existieren!" }
        return modelMapper.mapAll(officeRepository.findOfficesByOfficePatientsContaining(modelMapper.mapTo(patient)))
    }

    override fun getOfficeBySearchTextSpecialityNameOnly(searchText: String): List<OfficeDTO> {
        val specialities = specialityRepository.findSpecialitiesBySpecialityNameIgnoreCaseContaining(searchText)
        val workers = medicalWorkerRepository.findMedicalWorkerBySpecialitiesIn(specialities)
        return modelMapper.mapAll(officeRepository.findOfficesByOfficeWorkersIn(workers))
    }

    override fun getOfficeBySearchTextOfficeNameOnly(searchText: String): List<OfficeDTO> =
        modelMapper.mapAll(officeRepository.findOfficesByNameIgnoreCaseContaining(searchText))

    override fun getOfficeBySearchTextDoctorNameOnly(searchText: String): List<OfficeDTO> {
        val workers = medicalWorkerRepository.findMedicalWorkerByFirstNameIgnoreCaseContainingOrLastNameIgnoreCaseContaining(searchText, searchText)
        return modelMapper.mapAll(officeRepository.findOfficesByOfficeWorkersIn(workers))
    }

    override fun getPatientsByOfficeId(id: Long): List<PatientDTO> =
        officeRepository.getReferenceById(id).officePatients?.let { modelMapper.mapAll(it) } ?: emptyList()

    override fun getUnconfirmedPatients(id: Long): List<PatientDTO> =
        modelMapper.mapAll(patientRepository.getUnconfirmedPatients(findOffice(id)))

    override fun addPatientToOffice(officeId: Long, patientId: Long, code: RegistrationCodeDTO) {
        val office = findOffice(officeId)
        val patient = findPatient(patientId)
        try {
            validateRegistrationCode(patientId, code)
        } catch (e: InvalidRegistrationCodeException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message, e)
        }
        office.addOfficePatient(patient)
        officeRepository.save(office)
        chatThreadRepository.save(ChatThread(patient, office))
        registrationCodes.remove(patientId)
    }

    private fun validateRegistrationCode(patientId: Long, code: RegistrationCodeDTO) {
        val expected = registrationCodes[patientId]
            ?: throw ResourceNotFoundException("Registrierungscode konnte nicht gefunden werden. Bitte erzeugen Sie einen neuen Code.")
        if (LocalDateTime.now().isAfter(expected.expire)) {
            registrationCodes.remove(patientId)
            throw InvalidRegistrationCodeException("Der Code ist bereits abgelaufen. Bitte erzeugen Sie einen neuen Code.")
        }
        if (expected.code != code.code) {
            throw InvalidRegistrationCodeException("Der Code ist invalid. Bitte versuchen Sie es erneut.")
        }
    }

    @Transactional
    override fun deleteAppointmentsByOfficeANDPatient(officeId: Long, patientId: Long) =
        appointmentRepository.deleteAppointmentByOfficeAndPatient(findOffice(officeId), findPatient(patientId))

    override fun getRegistrationCode(patientId: Long): RegistrationCodeDTO {
        findPatient(patientId)
        return RegistrationCodeDTO().also { registrationCodes[patientId] = it }
    }

    private fun findOffice(id: Long): Office = officeRepository.findById(id)
        .orElseThrow { ResourceNotFoundException("Keine Praxis mit der ID: $id gespeichert.") }

    private fun findPatient(id: Long): Patient = patientRepository.findById(id)
        .orElseThrow { ResourceNotFoundException("Kein Patient mit der ID: $id gespeichert.") }
}
