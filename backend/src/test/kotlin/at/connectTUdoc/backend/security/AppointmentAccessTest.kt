package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.dao.AppointmentRepository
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

        assertEquals(200, call(OTHER_PATIENT, book(APPOINTMENT)).status)

        assertEquals("test-patient-01", appointments.findById(APPOINTMENT).get().patient!!.uid)
        assertEquals(before + 1, appointments.count())
    }

    // Office 4 is open on Wednesdays from 14:00 to 18:00
    private fun move(id: Long, begin: String, end: String) = put("$HOST/appointment").json("""{"id":$id,${time(begin, end)}}""")

    private fun book(id: Long) = post("$HOST/appointment").json("""{"id":$id,"patient":{"id":2},${time("15:00", "15:30")},
        "office":{"id":$OFFICE,"officehours":[{"daytype":"MITTWOCH","beginTime":"14:00","endTime":"18:00"}]}}""")

    private fun time(begin: String, end: String): String {
        val day = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))
        return """"appointmentBegin":"$day $begin","appointmentEnd":"$day $end""""
    }

    private fun MockHttpServletRequestBuilder.json(body: String) =
        contentType(MediaType.APPLICATION_JSON).content(body)
}
