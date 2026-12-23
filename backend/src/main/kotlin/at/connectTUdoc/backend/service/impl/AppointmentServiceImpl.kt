package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.AppointmentRepository
import at.connectTUdoc.backend.dao.OfficeRepository
import at.connectTUdoc.backend.dto.AppointmentDTO
import at.connectTUdoc.backend.exception.InvalidAppointmentException
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.Appointment
import at.connectTUdoc.backend.model.DayType
import at.connectTUdoc.backend.model.Office
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.service.AppointmentService
import at.connectTUdoc.backend.service.OfficeService
import at.connectTUdoc.backend.service.PatientService
import com.google.firebase.FirebaseException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class AppointmentServiceImpl : AppointmentService {

    private val log = LoggerFactory.getLogger(javaClass)
    private val dayFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    @Autowired
    private lateinit var patientService: PatientService

    @Autowired
    private lateinit var appointmentRepository: AppointmentRepository

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    @Autowired
    private lateinit var officeService: OfficeService

    @Autowired
    private lateinit var modelMapper: ModelMapper

    override fun findAppointmentsByOffice(office: Office): List<AppointmentDTO> =
        modelMapper.mapAll(appointmentRepository.findAppointmentsByOffice(office))

    override fun getAvailableAppointmentsByOfficeAndDate(officeId: Long, date: String): List<AppointmentDTO> {
        val office = officeRepository.findById(officeId).orElseThrow {
            ResourceNotFoundException("Es wurde versucht, verfügbare Termine zu erhalten, aber kein übereinstimmendes Amt gefunden!")
        }
        val day = LocalDate.parse(date, dayFormat)
        if (day.dayOfWeek >= DayOfWeek.SATURDAY) {
            return emptyList()
        }
        return modelMapper.mapAll(availableAppointments(office, day))
    }

    override fun getAllAppointmentsOfLoggedInUser(): List<AppointmentDTO> {
        val patient = try {
            patientService.retrieveCurrentPatient(currentUid())
        } catch (e: FirebaseException) {
            log.error("User not authenticated, {}", e.message)
            return emptyList()
        }
        return modelMapper.mapAll(appointmentRepository.findAppointmentsByPatient(modelMapper.mapTo<Patient>(patient), currentMinute()))
    }

    private fun timeSlotBeginnings(office: Office, dayType: DayType): List<LocalTime> {
        val beginnings = mutableListOf<LocalTime>()
        for (hours in office.getOfficehours()!!.filter { it.daytype == dayType }) {
            var begin = hours.beginTime!!
            beginnings += begin
            while (begin.plusMinutes(59).isBefore(hours.endTime)) {
                begin = begin.plusMinutes(30)
                beginnings += begin
            }
        }
        return beginnings
    }

    private fun availableAppointments(office: Office, day: LocalDate): List<Appointment> {
        val taken = appointmentRepository.findAppointmentsByOfficeAndAppointmentBeginBetween(office, day.atStartOfDay(), day.plusDays(1).atStartOfDay())
        return timeSlotBeginnings(office, day.dayOfWeek.toDayType()).mapNotNull { slot ->
            val begin = day.atTime(slot)
            val end = day.atTime(slot.plusMinutes(30))
            if (taken.any { it.overlaps(begin, end) }) null
            else Appointment().apply {
                appointmentBegin = begin
                appointmentEnd = end
                this.office = office
            }
        }
    }

    private fun Appointment.overlaps(begin: LocalDateTime, end: LocalDateTime): Boolean {
        val takenBegin = appointmentBegin!!
        val takenEnd = appointmentEnd!!
        return takenBegin.isAfter(begin) && takenBegin.isBefore(end) ||
                takenEnd.isAfter(begin) && takenEnd.isBefore(end) ||
                takenBegin.isBefore(begin) && takenEnd.isAfter(end) ||
                takenBegin.isEqual(begin) || takenEnd.isEqual(end)
    }

    override fun createAppointment(appointment: AppointmentDTO): AppointmentDTO {
        if (appointment.patient == null && appointment.patientName.isNullOrEmpty()) {
            log.info("No patient set for appointment, setting currently authenticated patient...")
            try {
                appointment.patient = patientService.retrieveCurrentPatient(currentUid())
            } catch (e: FirebaseException) {
                log.error("User not authenticated, {}", e.message)
            }
        }
        appointment.patient?.let { appointment.patientName = "${it.firstName} ${it.lastName}" }

        val newAppointment = modelMapper.mapTo<Appointment>(appointment)
        validate(newAppointment) { office, begin, end ->
            appointmentRepository.getOverlappingAppointmentsByOffice(office, begin, end)
        }
        return modelMapper.mapTo(appointmentRepository.save(newAppointment))
    }

    /** The appointment must be in the future, within the office hours and apart from all others that [findOverlapping] knows. */
    private fun validate(appointment: Appointment, findOverlapping: (Office, LocalDateTime, LocalDateTime) -> List<Appointment>) {
        try {
            val begin = appointment.appointmentBegin!!
            if (!begin.isAfter(currentMinute())) {
                throw InvalidAppointmentException("Termin muss in der Zukunft sein.")
            }
            val end = appointment.appointmentEnd!!
            if (!end.isAfter(begin)) {
                throw InvalidAppointmentException("Terminende muss nach Terminbeginn sein")
            }
            val office = appointment.office!!
            if (!office.isOpen(begin, end)) {
                throw InvalidAppointmentException("Termin ist außerhalb der Bürozeiten.")
            }
            if (findOverlapping(office, begin, end).isNotEmpty()) {
                throw InvalidAppointmentException("Der Termin überschneidet sich mit einem anderen Termin.")
            }
        } catch (e: InvalidAppointmentException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message, e)
        }
    }

    private fun Office.isOpen(begin: LocalDateTime, end: LocalDateTime): Boolean =
        begin.dayOfWeek == end.dayOfWeek && getOfficehours()!!.any {
            it.daytype == begin.dayOfWeek.toDayType() &&
                    !it.beginTime!!.isAfter(begin.toLocalTime()) &&
                    !it.endTime!!.isBefore(end.toLocalTime())
        }

    override fun updateAppointment(appointment: AppointmentDTO): AppointmentDTO {
        val stored = appointmentRepository.findById(appointment.id!!).orElseThrow()
        stored.appointmentBegin = appointment.appointmentBegin
        stored.appointmentEnd = appointment.appointmentEnd
        validate(stored) { office, begin, end ->
            appointmentRepository.getOverlappingAppointmentsByOfficeAndId(office, stored.id!!, begin, end)
        }
        return modelMapper.mapTo(appointmentRepository.save(stored))
    }

    override fun deleteAppointmentById(id: Long) {
        if (!appointmentRepository.existsById(id)) {
            throw ResourceNotFoundException("Es wurde kein Termin mit der id: $id gefunden.")
        }
        appointmentRepository.deleteById(id)
    }

    override fun getAppointmentBetweenDatesByOffice(officeId: Long, startDate: String, endDate: String): List<AppointmentDTO> {
        val office = modelMapper.mapTo<Office>(officeService.findOfficeById(officeId))
        val start = LocalDate.parse(startDate, dayFormat).atStartOfDay()
        val end = LocalDate.parse(endDate, dayFormat).atTime(LocalTime.MAX)
        return modelMapper.mapAll(appointmentRepository.getAppointmentsBetweenDatesByOffice(office, start, end))
    }

    private fun currentUid(): String = SecurityContextHolder.getContext().authentication!!.name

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
