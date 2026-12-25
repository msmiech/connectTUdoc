package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.next

private const val STAFF = "test-staff-06" // of office 4, which is open on Wednesdays from 14:00 to 18:00
private val WEDNESDAY = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))

/** FR-03: an appointment lies inside the office hours of one day, so it cannot block an office for weeks. */
class LongAppointmentTest : AbstractAccessTest() {

    @Autowired
    private lateinit var appointments: AppointmentRepository

    @Test
    fun appointmentsOverSeveralDays_cannotBeBooked() {
        val before = appointments.count()
        for (days in listOf(1L, 7L, 364L)) {
            assertRefused(call(STAFF, post("$HOST/appointment").contentType(MediaType.APPLICATION_JSON)
                .content("""{"office":{"id":4},"patientName":"Person",${time(days)}}""")), days)
        }
        assertEquals(before, appointments.count())
    }

    @Test
    fun appointments_cannotBeExtendedOverSeveralDays() {
        for (days in listOf(1L, 7L, 364L)) {
            assertRefused(call(STAFF, put("$HOST/appointment").contentType(MediaType.APPLICATION_JSON)
                .content("""{"id":4,${time(days)}}""")), days)
        }
    }

    private fun assertRefused(answer: MockHttpServletResponse, days: Long) =
        assertEquals(400 to "Termin ist außerhalb der Bürozeiten.", answer.status to answer.errorMessage, "$days days")

    private fun time(days: Long) =
        """"appointmentBegin":"$WEDNESDAY 15:00","appointmentEnd":"${WEDNESDAY.plusDays(days)} 15:30""""
}
