package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters.next
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors

private const val STAFF = "test-staff-06" // of office 4, which is open on Wednesdays from 14:00 to 18:00
private val WEDNESDAY = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))

/** QR-01: nobody can book a time twice, not even at the same moment. Each request has its own transaction. */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ParallelBookingTest : AbstractAccessTest() {

    @Autowired
    private lateinit var appointments: AppointmentRepository

    @Test
    fun onlyOneOfManyParallelBookingsSucceeds() {
        val before = appointments.count()

        // Half of them begin 15 minutes later, so they overlap without being equal
        val answers = inParallel((1..8).map { { book("Person $it", LocalTime.of(15, it % 2 * 15)) } })

        assertOnlyOneSucceeded(answers)
        assertEquals(before + 1, appointments.count())
    }

    @Test
    fun onlyOneOfTwoAppointmentsCanBeMovedToTheSameTime() {
        for (hour in 14..17) {
            assertOnlyOneSucceeded(inParallel(listOf(4, 7).map { { move(it, LocalTime.of(hour, 0)) } }))
        }
    }

    @Test
    fun bookingsNextToEachOtherAllSucceed() {
        val answers = inParallel((0..7).map { { book("Person $it", LocalTime.of(14, 0).plusMinutes(it * 30L)) } })

        assertEquals(List(8) { 200 }, answers.map { it.status })
    }

    private fun assertOnlyOneSucceeded(answers: List<MockHttpServletResponse>) {
        val (accepted, refused) = answers.partition { it.status == 200 }
        assertEquals(1, accepted.size, "Accepted bookings")
        for (answer in refused) {
            assertEquals(400 to "Der Termin überschneidet sich mit einem anderen Termin.", answer.status to answer.errorMessage)
        }
    }

    private fun <T> inParallel(requests: List<() -> T>): List<T> {
        val start = CyclicBarrier(requests.size)
        return Executors.newFixedThreadPool(requests.size).use { threads ->
            requests.map { request -> threads.submit(Callable { start.await(); request() }) }.map { it.get() }
        }
    }

    private fun book(name: String, begin: LocalTime) =
        call(STAFF, post("$HOST/appointment").contentType(MediaType.APPLICATION_JSON)
            .content("""{"office":{"id":4},"patientName":"$name",${time(begin)}}"""))

    private fun move(id: Int, begin: LocalTime) =
        call(STAFF, put("$HOST/appointment").contentType(MediaType.APPLICATION_JSON).content("""{"id":$id,${time(begin)}}"""))

    private fun time(begin: LocalTime) =
        """"appointmentBegin":"$WEDNESDAY $begin","appointmentEnd":"$WEDNESDAY ${begin.plusMinutes(30)}""""
}
