package at.connectTUdoc.backend.appointment.adapter

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import at.connectTUdoc.backend.security.AbstractAccessTest
import at.connectTUdoc.backend.security.HOST
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED
import org.springframework.transaction.annotation.Transactional
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.next
import java.time.temporal.TemporalAdjusters.previous

private const val PATIENT = "test-patient-01"
private const val OK = 200
private const val REFUSED = 400

// Office 4 is open on Wednesdays from 14:00 to 18:00
private const val OFFICE = 4
private val nextWednesday = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))
private val lastWednesday = LocalDate.now().with(previous(DayOfWeek.WEDNESDAY))

/**
 * FR-03: which times can be booked, and to which times an appointment can be moved.
 * Each request has its own transaction, as in real use. Otherwise a refused change would still be there for the next one.
 */
@Transactional(propagation = NOT_SUPPORTED)
@DirtiesContext // the bookings use up IDs that other tests expect
class BookingRulesTest : AbstractAccessTest() {

    @Autowired
    private lateinit var appointments: AppointmentRepository

    @AfterEach
    fun removeBookings() = appointments.deleteAll(appointments.findAll().filter { it.appointmentBegin!!.toLocalDate() == nextWednesday })

    @Test
    fun booking_followsTheRules() {
        assertEquals(OK, book("15:00", "15:30"))

        assertEquals(REFUSED, book("15:00", "15:30"), "taken")
        assertEquals(REFUSED, book("14:45", "15:15"), "partly taken")
        assertEquals(REFUSED, book("13:30", "14:30"), "begins before the office opens")
        assertEquals(REFUSED, book("17:30", "18:30"), "ends after the office closes")
        assertEquals(REFUSED, book("16:00", "16:30", lastWednesday), "past")
        assertEquals(OK, book("14:30", "15:00"), "directly before")
        assertEquals(OK, book("15:30", "16:00"), "directly after")
    }

    @Test
    fun moving_followsTheSameRules() {
        assertEquals(OK, book("15:00", "15:30"))
        val id = bookAndGetId("16:00", "16:30")

        assertEquals(REFUSED, move(id, "15:15", "15:45"), "partly taken")
        assertEquals(REFUSED, move(id, "17:45", "18:15"), "ends after the office closes")
        assertEquals(REFUSED, move(id, "16:00", "16:30", lastWednesday), "past")
        assertEquals(nextWednesday.atTime(16, 0), appointments.findById(id).get().appointmentBegin, "a refused move changes nothing")
        assertEquals(OK, move(id, "16:15", "16:45"), "only overlaps with its own old time")
    }

    @Test
    fun cancelledTime_canBeBookedAgain() {
        val id = bookAndGetId("15:00", "15:30")

        assertEquals(OK, call(PATIENT, delete("$HOST/appointment/$id")).status)

        assertEquals(OK, book("15:00", "15:30"))
    }

    private fun book(begin: String, end: String, day: LocalDate = nextWednesday) =
        call(PATIENT, post("$HOST/appointment").json("""{"office":{"id":$OFFICE},${time(begin, end, day)}}""")).status

    private fun bookAndGetId(begin: String, end: String): Long {
        assertEquals(OK, book(begin, end))
        return appointments.findAll().maxOf { it.id!! }
    }

    private fun move(id: Long, begin: String, end: String, day: LocalDate = nextWednesday) =
        call(PATIENT, put("$HOST/appointment").json("""{"id":$id,${time(begin, end, day)}}""")).status

    private fun time(begin: String, end: String, day: LocalDate) = """"appointmentBegin":"$day $begin","appointmentEnd":"$day $end""""

    private fun MockHttpServletRequestBuilder.json(body: String) = contentType(MediaType.APPLICATION_JSON).content(body)
}
