package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.AppointmentRepository
import at.connectTUdoc.backend.dao.ChatThreadRepository
import at.connectTUdoc.backend.dao.MedicalWorkerRepository
import at.connectTUdoc.backend.dao.OfficeRepository
import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.dao.RegistrationCodeRepository
import at.connectTUdoc.backend.dao.SpecialityRepository
import at.connectTUdoc.backend.dto.AddressDTO
import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.OfficeHourDTO
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.dto.RegistrationCodeDTO
import at.connectTUdoc.backend.exception.InvalidRegistrationCodeException
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.Address
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.model.MedWorkerType
import at.connectTUdoc.backend.model.MedicalWorker
import at.connectTUdoc.backend.model.Office
import at.connectTUdoc.backend.model.OfficeHour
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.model.RegistrationCode
import at.connectTUdoc.backend.model.Speciality
import at.connectTUdoc.backend.service.OfficeService
import jakarta.transaction.Transactional
import java.time.Instant
import org.modelmapper.ModelMapper
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class OfficeServiceImpl(
    private val medicalWorkerRepository: MedicalWorkerRepository,
    private val officeRepository: OfficeRepository,
    private val specialityRepository: SpecialityRepository,
    private val modelMapper: ModelMapper,
    private val appointmentRepository: AppointmentRepository,
    private val patientRepository: PatientRepository,
    private val chatThreadRepository: ChatThreadRepository,
    private val registrationCodeRepository: RegistrationCodeRepository
) : OfficeService {

    override fun findAllOffices(): List<OfficeDTO> = modelMapper.mapAll(officeRepository.findAll())

    override fun findOfficesByName(name: String): List<OfficeDTO> = modelMapper.mapAll(officeRepository.findOfficesByName(name))

    override fun findOfficeById(id: Long): OfficeDTO =
        modelMapper.mapTo(officeRepository.findById(id).orElseThrow { ResourceNotFoundException("Es wurde keine Praxis mit der id: $id gefunden.") })

    @Transactional
    override fun createOffice(office: OfficeDTO, uid: String): OfficeDTO {
        val staff = office.officeWorkers.orEmpty()
        val creator = staff.find { it.uid == uid } ?: MedicalWorkerDTO().apply { this.uid = uid }
        creator.type = MedWorkerType.DOCTOR
        office.officeWorkers = (listOf(creator) + (staff - creator)).toMutableList()
        return save(Office(), office)
    }

    @Transactional
    override fun updateOffice(office: OfficeDTO, uid: String): OfficeDTO = save(findOfficeAsDoctor(office.id, uid), office)

    @Transactional
    override fun deleteOfficeById(id: Long, uid: String) {
        val office = findOfficeAsDoctor(id, uid)
        if (chatThreadRepository.existsByOffice(office)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Diese Praxis hat noch Chats und kann nicht gelöscht werden.")
        }
        officeRepository.delete(office)
    }

    /**
     * Copies what a doctor may change, field by field.
     * IDs in [changes] never lead to other records, because the caller chooses them.
     */
    private fun save(office: Office, changes: OfficeDTO): OfficeDTO {
        office.name = changes.name
        office.phone = changes.phone
        office.fax = changes.fax
        office.email = changes.email
        changes.address?.let { address -> office.address = (office.address ?: Address()).apply { copyFrom(address) } }
        changes.getOfficehours()?.let { office.replaceHours(it) }
        changes.officeWorkers?.let { office.replaceStaff(it) }
        return modelMapper.mapTo(officeRepository.save(office))
    }

    private fun Address.copyFrom(address: AddressDTO) {
        street = address.street
        number = address.number
        door = address.door
        floor = address.floor
        place = address.place
        zip = address.zip
        city = address.city
        country = address.country
    }

    private fun Office.replaceHours(hours: List<OfficeHourDTO>) {
        if (hours.any { it.daytype == null || it.beginTime == null || it.endTime == null }) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Bürozeiten brauchen einen Wochentag, einen Beginn und ein Ende.")
        }
        val stored = getOfficehours() ?: ArrayList<OfficeHour>().also { setOfficeHours(it) }
        val known = stored.associateBy { it.id }.toMutableMap()
        val replaced = hours.map { hour ->
            (known.remove(hour.id) ?: OfficeHour()).apply {
                daytype = hour.daytype
                beginTime = hour.beginTime
                endTime = hour.endTime
            }
        }
        stored.clear()
        stored += replaced
    }

    private fun Office.replaceStaff(staff: List<MedicalWorkerDTO>) {
        val stored = officeWorkers ?: ArrayList<MedicalWorker>().also { officeWorkers = it }
        val known = stored.associateBy { it.uid }
        val replaced = staff.distinctBy { it.uid }.map { person -> (known[person.uid] ?: newColleague(person.uid)).apply { copyFrom(person) } }
        if (replaced.none { it.type == MedWorkerType.DOCTOR }) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Eine Praxis braucht mindestens einen Arzt.")
        }
        stored.clear()
        stored += replaced
    }

    private fun newColleague(uid: String?): MedicalWorker {
        if (uid.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Die uid fehlt.")
        }
        if (officeRepository.existsByOfficeWorkersUid(uid)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Diese Person arbeitet bereits in einer Praxis.")
        }
        return medicalWorkerRepository.findMedicalWorkerByUidEquals(uid) ?: MedicalWorker().apply { this.uid = uid }
    }

    private fun MedicalWorker.copyFrom(person: MedicalWorkerDTO) {
        preTitle = person.preTitle
        firstName = person.firstName
        lastName = person.lastName
        posTitle = person.posTitle
        seteMail(person.eMail)
        type = person.type ?: MedWorkerType.ASSISTANT
        val known = specialities.orEmpty().associateBy { it.specialityName }
        specialities = person.specialities.orEmpty().mapNotNull { it.specialityName }.distinct()
            .map { name -> known[name] ?: specialityRepository.findFirstBySpecialityName(name) ?: Speciality().apply { specialityName = name } }
            .toMutableList()
    }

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

    override fun getUnconfirmedPatients(id: Long, uid: String): List<PatientDTO> =
        modelMapper.mapAll(patientRepository.getUnconfirmedPatients(findOfficeAsStaff(id, uid)))

    // No rollback for a wrong code, because the attempt has to be counted
    @Transactional(dontRollbackOn = [ResponseStatusException::class])
    override fun addPatientToOffice(officeId: Long, patientId: Long, code: RegistrationCodeDTO, uid: String) {
        val office = findOfficeAsStaff(officeId, uid)
        val patient = findPatient(patientId)
        val expected = registrationCodeRepository.findByPatientId(patientId)
            ?: throw ResourceNotFoundException("Registrierungscode konnte nicht gefunden werden. Bitte erzeugen Sie einen neuen Code.")
        try {
            expected.check(code.code, Instant.now())
        } catch (e: InvalidRegistrationCodeException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message, e)
        }
        registrationCodeRepository.delete(expected)
        office.addOfficePatient(patient)
        officeRepository.save(office)
        if (chatThreadRepository.findFirstByPatientAndOfficeOrderById(patient, office) == null) {
            chatThreadRepository.save(ChatThread(patient, office))
        }
    }

    @Transactional
    override fun deleteAppointmentsByOfficeANDPatient(officeId: Long, patientId: Long, uid: String) =
        appointmentRepository.deleteAppointmentByOfficeAndPatient(findOfficeAsStaff(officeId, uid), findPatient(patientId))

    override fun getRegistrationCode(patientId: Long): RegistrationCodeDTO {
        findPatient(patientId)
        val code = registrationCodeRepository.save(RegistrationCode(patientId, Instant.now()))
        return RegistrationCodeDTO(code.code)
    }

    /** An office that is closed to this user gives the same answer as one that does not exist. */
    private fun findOfficeAsStaff(id: Long?, uid: String): Office = id?.let { officeRepository.findByIdOrNull(it) }?.takeIf { it.hasStaff(uid) }
        ?: throw ResourceNotFoundException("Keine Praxis mit der ID: $id gespeichert.")

    private fun findOfficeAsDoctor(id: Long?, uid: String): Office = findOfficeAsStaff(id, uid).also {
        if (!it.hasDoctor(uid)) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Nur Ärzte dürfen die Praxis ändern.")
        }
    }

    private fun findPatient(id: Long): Patient = patientRepository.findById(id)
        .orElseThrow { ResourceNotFoundException("Kein Patient mit der ID: $id gespeichert.") }
}
