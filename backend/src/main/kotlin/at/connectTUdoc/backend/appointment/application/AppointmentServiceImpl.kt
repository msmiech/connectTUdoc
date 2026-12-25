package at.connectTUdoc.backend.appointment.application

import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.appointment.domain.InvalidAppointmentException
import at.connectTUdoc.backend.appointment.domain.TimeSlot
import at.connectTUdoc.backend.common.application.CurrentUser
import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.common.application.currentUser
import at.connectTUdoc.backend.common.application.mapAll
import at.connectTUdoc.backend.common.application.mapTo
import at.connectTUdoc.backend.office.application.OfficeRepository
import at.connectTUdoc.backend.office.domain.DayType
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.application.PatientService
import at.connectTUdoc.backend.patient.domain.Patient
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import org.modelmapper.ModelMapper
import org.springframework.dao.CannotAcquireLockException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

private const val OVERLAP = "Der Termin überschneidet sich mit einem anderen Termin."

@Service
class AppointmentServiceImpl(
    private val patientService: PatientService,
    private val appointmentRepository: AppointmentRepository,
    private val officeRepository: OfficeRepository,
    private val modelMapper: ModelMapper
) : AppointmentService {

    private val dayFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    override fun getAvailableAppointmentsByOfficeAndDate(officeId: Long, date: String): List<AppointmentDTO> {
        val office = officeRepository.findById(officeId).orElseThrow {
            ResourceNotFoundException("Es wurde versucht, verfügbare Termine zu erhalten, aber kein übereinstimmendes Amt gefunden!")
        }
        val day = parseDay(date)
        if (day.dayOfWeek >= DayOfWeek.SATURDAY) {
            return emptyList()
        }
        return modelMapper.mapAll(availableAppointments(office, day))
    }

    private fun parseDay(date: String): LocalDate =
        try {
            LocalDate.parse(date, dayFormat)
        } catch (e: DateTimeParseException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Das Datum muss das Format TT-MM-JJJJ haben.", e)
        }

    override fun getAllAppointmentsOfLoggedInUser(): List<AppointmentDTO> {
        val patient = patientService.retrieveCurrentPatient(currentUser())
        return modelMapper.mapAll(appointmentRepository.findAppointmentsByPatient(modelMapper.mapTo<Patient>(patient), currentMinute()))
    }

    /** Every half hour that fits into the office hours. Counts them first, because adding to a [LocalTime] starts again at midnight. */
    private fun timeSlotBeginnings(office: Office, dayType: DayType): List<LocalTime> =
        office.getOfficehours()!!.filter { it.daytype == dayType }.flatMap { hours ->
            val begin = hours.beginTime!!
            val minutesOpen = Duration.between(begin, hours.endTime!!).toMinutes()
            (0 until minutesOpen / 30).map { begin.plusMinutes(it * 30) }
        }

    private fun availableAppointments(office: Office, day: LocalDate): List<Appointment> {
        val taken = appointmentRepository.findAppointmentsByOfficeAndAppointmentBeginBetween(office, day.atStartOfDay(), day.plusDays(1).atStartOfDay())
        return timeSlotBeginnings(office, day.dayOfWeek.toDayType()).mapNotNull { slot ->
            val wanted = TimeSlot(day.atTime(slot), day.atTime(slot.plusMinutes(30)))
            if (taken.any { it.timeSlot().overlaps(wanted) }) null
            else Appointment().apply {
                appointmentBegin = wanted.begin
                appointmentEnd = wanted.end
                this.office = office
            }
        }
    }

    /** Only takes IDs, the time and a name from the caller. Everything else comes from the login and the database. */
    override fun createAppointment(appointment: AppointmentDTO, user: CurrentUser): AppointmentDTO {
        val officeId = appointment.office?.id
        val bookedOffice = officeId?.let { officeRepository.findByIdOrNull(it) }
            ?: throw ResourceNotFoundException("Es wurde keine Praxis mit der id: $officeId gefunden.")
        val bookedPatient = findPatientToBook(appointment, bookedOffice, user)
        val newAppointment = Appointment().apply {
            office = bookedOffice
            patient = bookedPatient
            patientName = appointment.patientName.takeUnless { it.isNullOrEmpty() } ?: bookedPatient?.let { "${it.firstName} ${it.lastName}" }
            appointmentBegin = appointment.appointmentBegin
            appointmentEnd = appointment.appointmentEnd
        }
        validate(newAppointment) { office, begin, end ->
            appointmentRepository.getOverlappingAppointmentsByOffice(office, begin, end)
        }
        return modelMapper.mapTo(save(newAppointment))
    }

    /** SEC-04: staff book for patients of their office, or by name only. Everyone else books for themselves. */
    private fun findPatientToBook(appointment: AppointmentDTO, office: Office, user: CurrentUser): Patient? {
        val patientId = appointment.patient?.id
        if (office.hasStaff(user.uid)) {
            if (patientId != null) {
                return office.officePatients.orEmpty().find { it.id == patientId } ?: throw patientNotFound(patientId)
            }
            if (!appointment.patientName.isNullOrEmpty()) {
                return null
            }
        }
        val self = patientService.retrieveCurrentPatient(user)
        if (patientId != null && patientId != self.id) {
            throw patientNotFound(patientId)
        }
        return modelMapper.mapTo(self)
    }

    private fun patientNotFound(id: Long) = ResourceNotFoundException("Kein Patient mit der ID: $id gespeichert.")

    /** The appointment must be in the future, within the office hours and apart from all others that [findOverlapping] knows. */
    private fun validate(appointment: Appointment, findOverlapping: (Office, LocalDateTime, LocalDateTime) -> List<Appointment>) {
        try {
            val begin = appointment.appointmentBegin ?: throw InvalidAppointmentException("Der Terminbeginn fehlt.")
            val end = appointment.appointmentEnd ?: throw InvalidAppointmentException("Das Terminende fehlt.")
            if (!begin.isAfter(currentMinute())) {
                throw InvalidAppointmentException("Termin muss in der Zukunft sein.")
            }
            if (!end.isAfter(begin)) {
                throw InvalidAppointmentException("Terminende muss nach Terminbeginn sein")
            }
            val office = appointment.office!!
            if (!office.isOpen(begin, end)) {
                throw InvalidAppointmentException("Termin ist außerhalb der Bürozeiten.")
            }
            if (findOverlapping(office, begin, end).isNotEmpty()) {
                throw InvalidAppointmentException(OVERLAP)
            }
        } catch (e: InvalidAppointmentException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message, e)
        }
    }

    /**
     * QR-01: someone else may have booked the time after [validate] looked. Then the database refuses to save.
     * PostgreSQL reports a deadlock if two such bookings wait for each other. One of them still succeeds.
     */
    private fun save(appointment: Appointment): Appointment =
        try {
            appointmentRepository.saveAndFlush(appointment)
        } catch (e: DataIntegrityViolationException) {
            if ("appointments_do_not_overlap" !in e.message.orEmpty()) throw e // something else is wrong
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, OVERLAP, e)
        } catch (e: CannotAcquireLockException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, OVERLAP, e)
        }

    private fun Office.isOpen(begin: LocalDateTime, end: LocalDateTime): Boolean =
        begin.toLocalDate() == end.toLocalDate() && getOfficehours()!!.any {
            it.daytype == begin.dayOfWeek.toDayType() &&
                    !it.beginTime!!.isAfter(begin.toLocalTime()) &&
                    !it.endTime!!.isBefore(end.toLocalTime())
        }

    override fun updateAppointment(appointment: AppointmentDTO, uid: String): AppointmentDTO {
        val stored = findAppointment(appointment.id, uid)
        stored.appointmentBegin = appointment.appointmentBegin
        stored.appointmentEnd = appointment.appointmentEnd
        validate(stored) { office, begin, end ->
            appointmentRepository.getOverlappingAppointmentsByOfficeAndId(office, stored.id!!, begin, end)
        }
        return modelMapper.mapTo(save(stored))
    }

    override fun deleteAppointmentById(id: Long, uid: String) = appointmentRepository.delete(findAppointment(id, uid))

    /** An appointment that is closed to this user gives the same answer as one that does not exist. */
    private fun findAppointment(id: Long?, uid: String): Appointment =
        id?.let { appointmentRepository.findByIdOrNull(it) }?.takeIf { it.isOpenTo(uid) }
            ?: throw ResourceNotFoundException("Es wurde kein Termin mit der id: $id gefunden.")

    override fun getAppointmentBetweenDatesByOffice(officeId: Long, startDate: String, endDate: String, uid: String): List<AppointmentDTO> {
        val office = officeRepository.findByIdOrNull(officeId)?.takeIf { it.hasStaff(uid) }
            ?: throw ResourceNotFoundException("Es wurde keine Praxis mit der id: $officeId gefunden.")
        val start = parseDay(startDate).atStartOfDay()
        val end = parseDay(endDate).atTime(LocalTime.MAX)
        return modelMapper.mapAll(appointmentRepository.getAppointmentsBetweenDatesByOffice(office, start, end))
    }

    private fun currentMinute(): LocalDateTime = LocalDateTime.now().withSecond(0).withNano(0)

    private fun DayOfWeek.toDayType(): DayType = when (this) {
        DayOfWeek.MONDAY -> DayType.MONTAG
        DayOfWeek.TUESDAY -> DayType.DIENSTAG
        DayOfWeek.WEDNESDAY -> DayType.MITTWOCH
        DayOfWeek.THURSDAY -> DayType.DONNERSTAG
        DayOfWeek.FRIDAY -> DayType.FREITAG
        DayOfWeek.SATURDAY -> DayType.SAMSTAG
        DayOfWeek.SUNDAY -> DayType.SONNTAG
    }
}
