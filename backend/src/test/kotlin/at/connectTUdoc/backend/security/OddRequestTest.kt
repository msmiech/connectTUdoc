package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.chat.application.ChatThreadRepository
import at.connectTUdoc.backend.office.application.OfficeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.next

private const val PATIENT = "test-patient-01"
private const val DOCTOR = "test-staff-01" // of office 1
private const val NEW_USER = "unknown"
private val WEDNESDAY = LocalDate.now().with(next(DayOfWeek.WEDNESDAY))
private val TOO_LONG = "x".repeat(300)

data class OddRequest(val what: String, val status: Int, val user: String?, val method: String, val path: String, val body: String? = null) {
    override fun toString() = what
}

private val ODD_REQUESTS = listOf(
    OddRequest("booking without time", 400, PATIENT, "POST", "/appointment", """{"office":{"id":4}}"""),
    OddRequest("booking without end", 400, PATIENT, "POST", "/appointment", """{"office":{"id":4},"appointmentBegin":"$WEDNESDAY 15:00"}"""),
    OddRequest("booking without begin", 400, PATIENT, "POST", "/appointment", """{"office":{"id":4},"appointmentEnd":"$WEDNESDAY 15:00"}"""),
    OddRequest("booking for a very long name", 400, "test-staff-06", "POST", "/appointment",
        """{"office":{"id":4},"patientName":"$TOO_LONG","appointmentBegin":"$WEDNESDAY 15:00","appointmentEnd":"$WEDNESDAY 15:30"}"""),
    OddRequest("moving without end", 400, PATIENT, "PUT", "/appointment", """{"id":4,"appointmentBegin":"$WEDNESDAY 15:00"}"""),
    OddRequest("moving without ID", 404, PATIENT, "PUT", "/appointment", """{"appointmentBegin":"$WEDNESDAY 15:00","appointmentEnd":"$WEDNESDAY 15:30"}"""),
    OddRequest("free appointments on a wrong date", 400, null, "GET", "/appointment/available/4/99-99-2019"),
    OddRequest("free appointments on a date in another format", 400, null, "GET", "/appointment/available/4/2018-12-12"),
    OddRequest("appointments from a wrong date", 400, DOCTOR, "GET", "/appointment/office/1?start=x&end=01-12-2018"),
    OddRequest("appointments until a wrong date", 400, DOCTOR, "GET", "/appointment/office/1?start=01-12-2018&end="),

    OddRequest("office with a very long name", 400, NEW_USER, "POST", "/office", """{"name":"$TOO_LONG"}"""),
    OddRequest("office hours without weekday", 400, NEW_USER, "POST", "/office", """{"officehours":[{"beginTime":"08:00","endTime":"12:00"}]}"""),
    OddRequest("office hours without begin", 400, NEW_USER, "POST", "/office", """{"officehours":[{"daytype":"MITTWOCH","endTime":"12:00"}]}"""),
    OddRequest("office hours without end", 400, NEW_USER, "POST", "/office", """{"officehours":[{"daytype":"MITTWOCH","beginTime":"08:00"}]}"""),
    OddRequest("null in the office hours", 400, NEW_USER, "POST", "/office", """{"officehours":[null]}"""),
    OddRequest("null in the staff", 400, NEW_USER, "POST", "/office", """{"officeWorkers":[null]}"""),
    OddRequest("null in the specialities", 400, NEW_USER, "POST", "/office", """{"officeWorkers":[{"uid":"new","specialities":[null]}]}"""),
    OddRequest("changing an office without ID", 404, DOCTOR, "PUT", "/office", """{"name":"New"}"""),
    OddRequest("deleting an office with chats", 409, DOCTOR, "DELETE", "/office/1"),

    OddRequest("chat with an office that has none", 404, "test-patient-02", "GET", "/chat/officeThread/2"),
    OddRequest("message with a character that PostgreSQL cannot store", 400, PATIENT, "POST", "/chat/message/1", "a\u0000b"),
    OddRequest("attachment of a message without one", 404, PATIENT, "GET", "/chat/attachment/1")
)

/** QR-07: a request that makes no sense gets a fitting answer and does not end in an error of the backend. */
class OddRequestTest : AbstractAccessTest() {

    @Autowired
    private lateinit var chats: ChatThreadRepository

    @Autowired
    private lateinit var offices: OfficeRepository

    @ParameterizedTest
    @MethodSource("oddRequests")
    fun oddRequest_getsAFittingAnswer(odd: OddRequest) {
        val request = request(HttpMethod.valueOf(odd.method), HOST + odd.path)
        odd.body?.let { request.contentType(MediaType.APPLICATION_JSON).content(it) }

        assertEquals(odd.status, call(odd.user, request).status)
    }

    @Test
    fun attachmentWithoutNameOrContent_isRefused() {
        for (file in listOf(MockMultipartFile("file", "", "application/pdf", byteArrayOf(1)), MockMultipartFile("file", "a.pdf", "application/pdf", byteArrayOf()))) {
            assertEquals(400, call(PATIENT, multipart("$HOST/chat/attachment/1").file(file).param("message", "Mein Befund")).status)
        }
    }

    /** FR-05: one chat for a patient and an office. A second one made the first one unreachable. */
    @Test
    fun startingAChatAgain_opensTheSameChat() {
        val before = chats.count()

        val answer = call(PATIENT, post("$HOST/chat/thread").contentType(MediaType.APPLICATION_JSON).content("1"))

        assertTrue(answer.contentAsString.startsWith("""{"id":1,"""), answer.contentAsString.take(20))
        assertEquals(before, chats.count())
        assertEquals(200, call(PATIENT, get("$HOST/chat/officeThread/1")).status)
    }

    @Test
    fun officeWithChats_staysWhenSomeoneTriesToDeleteIt() {
        assertEquals(409, call(DOCTOR, delete("$HOST/office/1")).status)
        assertTrue(offices.existsById(1))
    }

    companion object {
        @JvmStatic
        fun oddRequests() = ODD_REQUESTS
    }
}
