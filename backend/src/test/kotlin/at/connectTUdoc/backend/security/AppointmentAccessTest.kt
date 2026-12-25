package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.next

// In the test data, this appointment is between patient 1 and office 4
private const val APPOINTMENT = 4L
private const val OFFICE = 4L
private const val PATIENT = "test-patient-01"
private const val STAFF = "test-staff-06"

private const val OTHER_PATIENT = "test-patient-02" // also has an appointment at office 4
private const val STAFF_ELSEWHERE = "test-staff-01" // patient 1 also has an appointment at their office
private const val UNKNOWN_USER = "unknown"

// What a caller claims. The office is closed at night
private const val HOURS = """{"daytype":"MITTWOCH","beginTime":"01:00","endTime":"23:00"}"""

private val outsiders = listOf(OTHER_PATIENT, STAFF_ELSEWHERE, UNKNOWN_USER)

/** SEC-04: only the patient and the staff of the office can use an appointment. */
class AppointmentAccessTest : AbstractAccessTest() {

    @Autowired
    private lateinit var appointments: AppointmentRepository

    @Test
    fun appointment_canOnlyBeMovedByPatientAndStaff() {
        assertHidden(outsiders, APPOINTMENT) { move(it, "14:00", "14:30") }
        assertEquals(2018, appointments.findById(APPOINTMENT).get().appointmentBegin!!.year)

        assertAllowed(listOf(PATIENT, STAFF), APPOINTMENT) { move(it, "14:00", "14:30") }
    }

    @Test
    fun appointment_canOnlyBeCancelledByPatientAndStaff() {
        assertHidden(outsiders, APPOINTMENT) { delete("$HOST/appointment/$it") }
        assertTrue(appointments.existsById(APPOINTMENT))

        assertAllowed(listOf(PATIENT), APPOINTMENT) { delete("$HOST/appointment/$it") }
        assertAllowed(listOf(STAFF), 7) { delete("$HOST/appointment/$it") } // of patient 2 at the same office
        assertFalse(appointments.existsById(APPOINTMENT))
        assertFalse(appointments.existsById(7))
    }

    @Test
    fun appointmentsOfAnOffice_areOnlyVisibleForItsStaff() {
        val calendar = { office: Long -> get("$HOST/appointment/office/$office").param("start", "01-12-2018").param("end", "28-02-2019") }

        assertAllowed(listOf(STAFF), OFFICE, calendar)
        assertHidden(outsiders + PATIENT, OFFICE, calendar)
    }

    @Test
    fun patients_onlySeeTheirOwnAppointments() {
        assertEquals(200, call(PATIENT, move(APPOINTMENT, "14:00", "14:30")).status)

        assertThat(call(PATIENT, get("$HOST/appointment/patient")).contentAsString, containsString("\"id\":$APPOINTMENT,"))
        assertEquals("[]", call(OTHER_PATIENT, get("$HOST/appointment/patient")).contentAsString)
    }

    @Test
    fun booking_cannotReplaceAnExistingAppointment() {
        val before = appointments.count()

        assertEquals(200, call(OTHER_PATIENT, book(id = APPOINTMENT)).status)

        assertEquals(1, appointments.findById(APPOINTMENT).get().patient!!.id)
        assertEquals(before + 1, appointments.count())
    }

    @Test
    fun patients_onlyBookForThemselves() {
        assertHidden(listOf(PATIENT, UNKNOWN_USER), 3) { patient -> book(patient) }

        assertEquals(200, call(PATIENT, book(patient = 1)).status)
        assertEquals(200, call(OTHER_PATIENT, book(name = "Child", begin = "16:00", end = "16:30")).status)
        assertEquals(PATIENT to "Hans Mueller", newest(2).patient!!.uid to newest(2).patientName)
        assertEquals(OTHER_PATIENT to "Child", newest(1).patient!!.uid to newest(1).patientName)
    }

    @Test
    fun staff_onlyBooksForPatientsOfTheirOffice() {
        // Patient 1 is registered at office 4. Patient 3 is not
        assertHidden(listOf(STAFF), 3) { patient -> book(patient) }

        assertEquals(200, call(STAFF, book(patient = 1)).status)
        assertEquals(PATIENT, newest(1).patient!!.uid)
        assertEquals(200, call(STAFF, book(name = "Someone", begin = "16:00", end = "16:30")).status)
        assertEquals(null to "Someone", newest(1).patient to newest(1).patientName)
    }

    /** Anyone can create an office. This must not open the data of patients. */
    @Test
    fun newOffice_doesNotGiveAccessToPatients() {
        val created = call(UNKNOWN_USER, post("$HOST/office").json("""{"name":"Mine","officehours":[$HOURS]}""")).contentAsString
        val office = Regex(""""id":(\d+)""").find(created)!!.groupValues[1].toLong()

        assertEquals(404, call(UNKNOWN_USER, book(patient = 3, office = office)).status)
        assertEquals("[]", call(UNKNOWN_USER, get("$HOST/office/$office/patients/unconfirmed")).contentAsString)
    }

    @Test
    fun booking_usesTheStoredOfficeHours() {
        assertEquals(400, call(PATIENT, book(begin = "20:00", end = "20:30")).status)
        assertEquals(404, call(PATIENT, book(office = 9999)).status)
    }

    private fun newest(position: Int) = appointments.findAll().sortedByDescending { it.id }[position - 1]

    // Office 4 is open on Wednesdays from 14:00 to 18:00
    private fun move(id: Long, begin: String, end: String) = put("$HOST/appointment").json("""{"id":$id,${time(begin, end)}}""")

    private fun book(patient: Long? = null, id: Long? = null, name: String? = null, office: Long = OFFICE, begin: String = "15:00", end: String = "15:30") =
        post("$HOST/appointment").json("""{"id":$id,${time(begin, end)},"office":{"id":$office,"officehours":[$HOURS]},
            "patient":${patient?.let { """{"id":$it}""" }},"patientName":${name?.let { "\"$it\"" }}}""")

    private fun time(begin: String, end: String): String {
        val day = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))
        return """"appointmentBegin":"$day $begin","appointmentEnd":"$day $end""""
    }

    private fun MockHttpServletRequestBuilder.json(body: String) =
        contentType(MediaType.APPLICATION_JSON).content(body)
}
