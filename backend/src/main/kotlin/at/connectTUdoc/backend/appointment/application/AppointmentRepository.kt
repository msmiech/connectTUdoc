package at.connectTUdoc.backend.appointment.application

import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.domain.Patient
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDateTime

/** The same rule as TimeSlot.overlaps */
private const val OVERLAPS = "a.appointmentBegin < :end AND :start < a.appointmentEnd"

interface AppointmentRepository : JpaRepository<Appointment, Long> {

    fun findAppointmentsByOffice(office: Office): List<Appointment>

    /** Appointments of the patient that begin at [start] or later. */
    @Query("Select a from Appointment a where a.patient = :patient AND a.appointmentBegin >= :start")
    fun findAppointmentsByPatient(patient: Patient, start: LocalDateTime): List<Appointment>

    fun findAppointmentsByOfficeAndAppointmentBeginBetween(office: Office, begin: LocalDateTime, end: LocalDateTime): List<Appointment>

    /** Appointments that lie completely between [start] and [end]. */
    @Query("Select a from Appointment a where a.office = :office AND a.appointmentBegin >= :start AND a.appointmentEnd <= :end")
    fun getAppointmentsBetweenDatesByOffice(office: Office, start: LocalDateTime, end: LocalDateTime): List<Appointment>

    @Query("Select a from Appointment a where a.office = :office AND $OVERLAPS")
    fun getOverlappingAppointmentsByOffice(office: Office, start: LocalDateTime, end: LocalDateTime): List<Appointment>

    /** Leaves out the appointment with this [id], so that it can be moved. */
    @Query("Select a from Appointment a where a.office = :office AND a.id <> :id AND $OVERLAPS")
    fun getOverlappingAppointmentsByOfficeAndId(office: Office, id: Long, start: LocalDateTime, end: LocalDateTime): List<Appointment>

    fun deleteAppointmentByOfficeAndPatient(office: Office, patient: Patient)
}
