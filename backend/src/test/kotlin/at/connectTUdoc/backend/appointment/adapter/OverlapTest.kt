package at.connectTUdoc.backend.appointment.adapter

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.office.application.OfficeRepository
import at.connectTUdoc.backend.utils.AbstractWebTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters.next

private const val OFFICE = 4L // open on Wednesdays from 14:00 to 18:00
private val WEDNESDAY = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))

/** The quarter hours from [first] up to, but not including, [end]. */
private data class Quarters(val first: Int, val end: Int) {
    val begin = LocalTime.of(14, 30).plusMinutes(first * 15L)
    val finish = LocalTime.of(14, 30).plusMinutes(end * 15L)

    /** Counts instead of comparing, so that this test does not repeat the rule it checks. */
    fun shares(other: Quarters) = (first until end).intersect(other.first until other.end).isNotEmpty()
}

/** FR-03: compares every position of two appointments between 14:30 and 16:30, in steps of 15 minutes. */
class OverlapTest : AbstractWebTest() {

    @Autowired
    private lateinit var appointments: AppointmentRepository

    @Autowired
    private lateinit var offices: OfficeRepository

    private val all = (0..7).flatMap { first -> (first + 1..8).map { Quarters(first, it) } }

    @Test
    fun overlappingAppointments_areFound() {
        val office = offices.getReferenceById(OFFICE)
        for (taken in all) {
            val saved = save(taken)
            for (wanted in all) {
                val found = appointments.getOverlappingAppointmentsByOffice(office, WEDNESDAY.atTime(wanted.begin), WEDNESDAY.atTime(wanted.finish))
                assertEquals(if (taken.shares(wanted)) listOf(saved) else emptyList<Appointment>(), found, "$taken taken, $wanted wanted")
            }
            delete(saved)
        }
    }

    @Test
    fun freeTimes_leaveOutWhatIsTaken() {
        val halfHours = (0..6 step 2).map { Quarters(it, it + 2) }
        val whenEmpty = freeTimes()
        for (taken in all) {
            val saved = save(taken)
            val expected = whenEmpty - halfHours.filter { it.shares(taken) }.map { it.begin.toString() }.toSet()
            assertEquals(expected, freeTimes(), "$taken taken")
            delete(saved)
        }
    }

    private fun save(taken: Quarters): Appointment = appointments.saveAndFlush(Appointment().apply {
        office = offices.getReferenceById(OFFICE)
        appointmentBegin = WEDNESDAY.atTime(taken.begin)
        appointmentEnd = WEDNESDAY.atTime(taken.finish)
    })

    private fun delete(appointment: Appointment) {
        appointments.delete(appointment)
        appointments.flush()
    }

    private fun freeTimes(): List<String> {
        val day = WEDNESDAY.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
        val answer = mvc.perform(get("/appointment/available/$OFFICE/$day")).andReturn().response.contentAsString
        return Regex(""""appointmentBegin":"\S+ ([\d:]+)"""").findAll(answer).map { it.groupValues[1] }.toList()
    }
}
