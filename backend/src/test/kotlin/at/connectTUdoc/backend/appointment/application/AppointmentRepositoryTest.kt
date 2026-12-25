package at.connectTUdoc.backend.appointment.application

import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.office.application.OfficeRepository
import at.connectTUdoc.backend.patient.application.PatientRepository
import at.connectTUdoc.backend.utils.FreshTables
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import

/**
 * This class contains the test cases for the repository tests for the specific class and the database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
class AppointmentRepositoryTest {
    @Autowired
    private lateinit var appointmentRepository: AppointmentRepository

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    @Autowired
    private lateinit var patientRepository: PatientRepository

    @Test
    fun findAppointmentById_shouldReturnAppointment() {
        val optionalAppointment = appointmentRepository.findById(1L)
        assertTrue(optionalAppointment.isPresent())
    }

    @Test
    fun findAppointmentsByOfficeAndDate_shouldReturnTwoAppointments() {
        val officeOptional = officeRepository.findById(1L)
        val office = officeOptional.get()
        val appointments = appointmentRepository.findAppointmentsByOfficeAndAppointmentBeginBetween(office,
            LocalDateTime.of(2018, 12, 10, 0, 0),
            LocalDateTime.of(2018, 12, 10, 23, 59))
        assertEquals(2, appointments.size)
        val appointmentResult1 = appointments[0]
        assertEquals(10, appointmentResult1.appointmentBegin!!.dayOfMonth)
        assertEquals(12, appointmentResult1.appointmentBegin!!.monthValue)
        assertEquals(2018, appointmentResult1.appointmentBegin!!.year)
    }

    @Test
    fun deleteAppointmentById_deletesAppointmentWithExistingId() {
        val toDelete = appointmentRepository.findById(3L).orElse(null)
        assertNotNull(toDelete)
        appointmentRepository.deleteById(3L)
        val isDeleted = appointmentRepository.findById(3L).orElse(null)
        assertNull(isDeleted)
    }

    @Test
    fun deleteAppointmentById_shouldDeleteNothingIfAppointmentDoesNotExist() {
        appointmentRepository.deleteById(0L)

        assertEquals(8, appointmentRepository.count())
    }

    @Test
    fun saveAppointment_shouldSaveNewAppointment() {
        val appointment = Appointment()

        val office = officeRepository.getReferenceById(1L)

        appointment.id = 2L
        appointment.appointmentBegin = LocalDateTime.of(2018, 12, 15, 8, 0)
        appointment.appointmentBegin = LocalDateTime.of(2018, 12, 15, 8, 30)
        appointment.patientName = "Test Patient 1"
        appointment.office = office

        val saved = appointmentRepository.save(appointment)

        assertEquals(appointment.id, saved.id)

        assertEquals(appointment.id, saved.id)
        assertEquals(appointment.appointmentBegin, saved.appointmentBegin)
        assertEquals(appointment.appointmentEnd, saved.appointmentEnd)
        assertEquals(appointment.patientName, saved.patientName)
        assertEquals(appointment.office!!.name, saved.office!!.name)
    }

    @Test
    fun updateAppointment_shouldUpdateExistingAppointment() {
        val appointment = appointmentRepository.getReferenceById(3L)

        appointment.appointmentBegin = appointment.appointmentBegin!!.plusHours(2)
        appointment.appointmentEnd = appointment.appointmentEnd!!.plusHours(2)

        val updated = appointmentRepository.save(appointment)

        assertEquals(appointment.appointmentBegin, updated.appointmentBegin)
        assertEquals(appointment.appointmentEnd, updated.appointmentEnd)
    }

    @Test
    fun getAppointmentsBetweenDatesByOffice_shouldReturnListOfAppointments() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 0, 0, 0)
        val end = LocalDateTime.of(2018, 12, 10, 23, 59, 59)

        val appointments = appointmentRepository.getAppointmentsBetweenDatesByOffice(office, start, end)
        val expected = listOf(appointmentRepository.getReferenceById(1L), appointmentRepository.getReferenceById(5L))
        assertEquals(expected, appointments)
    }

    @Test
    fun getAppointmentsBetweenDatesByOffice_shouldReturnListOfOneAppointment() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 9, 29, 59)
        val end = LocalDateTime.of(2018, 12, 10, 10, 59, 59)

        val appointments = appointmentRepository.getAppointmentsBetweenDatesByOffice(office, start, end)
        val expected = listOf(appointmentRepository.getReferenceById(5L))
        assertEquals(expected, appointments)
    }
    @Test
    fun getOverlappingAppointmentsByOffice_shouldReturnListOfOneAppointmentOverlappingBeginningAndEnd() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 10, 59)
        val end = LocalDateTime.of(2018, 12, 10, 11, 31)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOffice(office, start, end)
        val expected = listOf(appointmentRepository.getReferenceById(1L))
        assertEquals(expected, appointments)
    }

    @Test
    fun getOverlappingAppointmentsByOffice_shouldReturnListOfOneAppointmentOverlappingAtTheBeginning() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 10, 59)
        val end = LocalDateTime.of(2018, 12, 10, 11, 1)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOffice(office, start, end)
        val expected = listOf(appointmentRepository.getReferenceById(1L))
        assertEquals(expected, appointments)
    }

    @Test
    fun getOverlappingAppointmentsByOffice_shouldReturnListOfOneAppointmentOverlappingAtTheEnd() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 11, 29)
        val end = LocalDateTime.of(2018, 12, 10, 11, 31)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOffice(office, start, end)
        val expected = listOf(appointmentRepository.getReferenceById(1L))
        assertEquals(expected, appointments)
    }

    @Test
    fun getOverlappingAppointmentsByOffice_shouldReturnZeroAppointments() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 10, 0)
        val end = LocalDateTime.of(2018, 12, 10, 11, 0)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOffice(office, start, end)
        assertEquals(0, appointments.size)
    }

    @Test
    fun getOverlappingAppointmentsByOfficeAndId_shouldReturnListOfOneAppointmentOverlappingAtTheBeginning() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 10, 30)
        val end = LocalDateTime.of(2018, 12, 10, 11, 0)

        var appointment = Appointment()
        appointment.patientName = "Max Musterman"
        appointment.office = office
        appointment.appointmentBegin = start
        appointment.appointmentEnd = end
        appointment = appointmentRepository.save(appointment)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOfficeAndId(office, appointment.id!!, start, end.plusMinutes(1))
        val expected = listOf(appointmentRepository.getReferenceById(1L))
        assertEquals(expected, appointments)
    }

    @Test
    fun getOverlappingAppointmentsByOfficeAndId_shouldReturnListOfOneAppointmentOverlappingAtTheEnd() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 10, 30)
        val end = LocalDateTime.of(2018, 12, 10, 11, 0)

        var appointment = Appointment()
        appointment.patientName = "Max Musterman"
        appointment.office = office
        appointment.appointmentBegin = start
        appointment.appointmentEnd = end
        appointment = appointmentRepository.save(appointment)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOfficeAndId(office, appointment.id!!, start.plusMinutes(59), end.plusMinutes(31))
        val expected = listOf(appointmentRepository.getReferenceById(1L))
        assertEquals(expected, appointments)
    }

    @Test
    fun getOverlappingAppointmentsByOfficeAndId_shouldReturnZeroAppointments() {
        val office = officeRepository.getReferenceById(1L)
        val start = LocalDateTime.of(2018, 12, 10, 10, 30)
        val end = LocalDateTime.of(2018, 12, 10, 11, 0)

        var appointment = Appointment()
        appointment.patientName = "Max Musterman"
        appointment.office = office
        appointment.appointmentBegin = start
        appointment.appointmentEnd = end
        appointment = appointmentRepository.save(appointment)

        val appointments = appointmentRepository.getOverlappingAppointmentsByOfficeAndId(office, appointment.id!!, start.minusMinutes(1), end)
        assertEquals(0, appointments.size)
    }
    @Test
    fun deleteAppointmentByOfficeAndPatient_shouldDeleteOneAppointment() {
        val office = officeRepository.getReferenceById(3L)
        val patient = patientRepository.getReferenceById(3L)

        assertEquals(2, appointmentRepository.findAppointmentsByOffice(office).size)

        appointmentRepository.deleteAppointmentByOfficeAndPatient(office, patient)

        assertEquals(1, appointmentRepository.findAppointmentsByOffice(office).size)
    }

    @Test
    fun deleteAppointmentByOfficeAndPatient_shouldDeleteZeroAppointments() {
        val office = officeRepository.getReferenceById(1L)
        val patient = patientRepository.getReferenceById(3L)

        assertEquals(2, appointmentRepository.findAppointmentsByOffice(office).size)

        appointmentRepository.deleteAppointmentByOfficeAndPatient(office, patient)

        assertEquals(2, appointmentRepository.findAppointmentsByOffice(office).size)
    }
}
