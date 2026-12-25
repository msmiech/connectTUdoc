package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.chat.application.ChatMessageRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionDefinition
import org.springframework.transaction.support.TransactionTemplate
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters.next

/** The requests are about office 1 and patient 1, who is registered there. In the test data, these users exist: */
private enum class User(val uid: String?) {
    NOBODY(null),
    NEW_USER("unknown"),
    PATIENT("test-patient-01"),
    OTHER_PATIENT("test-patient-02"),
    ASSISTANT("test-staff-02"),
    DOCTOR("test-staff-01"),
    DOCTOR_ELSEWHERE("test-staff-03")
}

private val EVERYONE = User.entries.toSet()
private val LOGGED_IN = EVERYONE - User.NOBODY
private val PATIENTS = setOf(User.PATIENT, User.OTHER_PATIENT)
private val STAFF = setOf(User.ASSISTANT, User.DOCTOR)
private val ALL_STAFF = STAFF + User.DOCTOR_ELSEWHERE
private val PATIENT_AND_STAFF = STAFF + User.PATIENT
private val ONLY_DOCTOR = setOf(User.DOCTOR)

private val MONDAY = LocalDate.now().with(next(DayOfWeek.MONDAY))

/** One line of the table. [path] is an example for [endpoint]. */
data class Access(val endpoint: String, val path: String, val body: String?, val allowed: Set<Any>) {
    override fun toString() = endpoint
}

private fun access(endpoint: String, allowed: Set<User>, path: String = endpoint.substringAfter(' '), body: String? = null) =
    Access(endpoint, path, body, allowed)

private val ACCESS = listOf(
    access("GET /office", EVERYONE),
    access("GET /office/{id}", EVERYONE, "/office/1"),
    access("GET /office/searchText/{searchText}", EVERYONE, "/office/searchText/Mayer"),
    access("GET /office/searchTextNameOnly/{searchText}", EVERYONE, "/office/searchTextNameOnly/Mayer"),
    access("GET /office/searchTextSpecialityNameOnly/{searchText}", EVERYONE, "/office/searchTextSpecialityNameOnly/Dentist"),
    access("GET /office/searchTextDoctorNameOnly/{searchText}", EVERYONE, "/office/searchTextDoctorNameOnly/Mayer"),
    access("GET /appointment/available/{officeId}/{date}", EVERYONE, "/appointment/available/1/10-12-2018"),

    access("GET /office/searchOfficeByMedicalWorker/{medicalWorkerID}", LOGGED_IN, "/office/searchOfficeByMedicalWorker/1"),
    access("GET /medicine/{id}", LOGGED_IN, "/medicine/1329497"),
    access("GET /dummy", LOGGED_IN),

    // About the user who asks
    access("GET /patient/current", LOGGED_IN),
    access("POST /patient/subscribe", LOGGED_IN, body = "device"),
    access("GET /appointment/patient", LOGGED_IN),
    access("GET /office/patientOffices", PATIENTS),
    access("GET /office/patient/registrationcode", PATIENTS),
    access("GET /medicalworker/fire", ALL_STAFF),
    access("GET /office/searchOfficeByLoggedInMedicalUser", ALL_STAFF),
    access("GET /office/officePatients", ALL_STAFF),
    access("POST /office/subscribe", ALL_STAFF, body = "device"),
    access("GET /chat/thread", PATIENTS + ALL_STAFF),
    access("GET /chat/officeThread/{officeID}", PATIENTS, "/chat/officeThread/1"),

    access("POST /appointment", LOGGED_IN, body = """{"patientName":"Eva","office":{"id":1,
        "officehours":[{"daytype":"MONTAG","beginTime":"07:00","endTime":"12:00"}]},
        "appointmentBegin":"$MONDAY 08:00","appointmentEnd":"$MONDAY 08:30"}"""),
    access("PUT /appointment", PATIENT_AND_STAFF, body = """{"id":1,"appointmentBegin":"$MONDAY 08:00","appointmentEnd":"$MONDAY 08:30"}"""),
    access("DELETE /appointment/{id}", PATIENT_AND_STAFF, "/appointment/1"),
    access("GET /appointment/office/{id}", STAFF, "/appointment/office/1?start=01-12-2018&end=28-02-2019"),

    // A patient names the office, staff names the patient. Patient 1 is also registered at the office of the other doctor
    access("POST /chat/thread", PATIENTS + ALL_STAFF, body = "1"),
    access("GET /chat/thread/{threadID}", PATIENT_AND_STAFF, "/chat/thread/1"),
    access("GET /chat/message/{threadID}", PATIENT_AND_STAFF, "/chat/message/1"),
    access("POST /chat/message/{threadID}", PATIENT_AND_STAFF, "/chat/message/1", "Hallo"),
    access("POST /chat/attachment/{threadID}", PATIENT_AND_STAFF, "/chat/attachment/1"),
    access("GET /chat/attachment/{messageid}", PATIENT_AND_STAFF, "/chat/attachment/$ATTACHMENT"),

    access("POST /office", LOGGED_IN - ALL_STAFF, body = """{"name":"New"}"""), // staff already has an office
    access("PUT /office", ONLY_DOCTOR, body = """{"id":1,"name":"New"}"""),
    access("DELETE /office/{id}", setOf(User.DOCTOR_ELSEWHERE), "/office/2"), // their office, because office 1 has chats
    access("GET /office/{id}/patients/unconfirmed", STAFF, "/office/1/patients/unconfirmed"),
    access("DELETE /office/{officeid}/patient/{patientid}", STAFF, "/office/1/patient/1"),
    access("PUT /office/{officeid}/patient/{patientid}", STAFF, "/office/1/patient/1", CODE)
)

private const val ATTACHMENT = "ATTACHMENT"
private const val CODE = "CODE"

/** SEC-01, SEC-04, SEC-05: who can use which endpoint. An endpoint without a line in the table fails the test. */
class AccessTableTest : AbstractAccessTest() {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private lateinit var mapping: RequestMappingHandlerMapping

    @Autowired
    private lateinit var transactions: PlatformTransactionManager

    @Autowired
    private lateinit var messages: ChatMessageRepository

    @Test
    fun everyEndpoint_isInTheTable() {
        val endpoints = mapping.handlerMethods.filterValues { it.beanType.packageName.startsWith("at.connectTUdoc") }.keys
            .flatMap { info -> info.methodsCondition.methods.flatMap { method -> info.patternValues.map { "$method $it" } } }

        assertEquals(endpoints.sorted().joinToString("\n"), ACCESS.map { it.endpoint }.sorted().joinToString("\n"))
    }

    @ParameterizedTest
    @MethodSource("table")
    fun endpoint_isOnlyOpenForTheUsersInTheTable(access: Access) {
        assertEquals(access.allowed, User.entries.filter { isAllowed(it, access) }.toSet())
    }

    private fun isAllowed(user: User, access: Access): Boolean = undoAfterwards {
        val status = call(user.uid, requestFor(access)).status
        check(status == 200 || status in listOf(401, 403, 404, 409)) { "$user gets the status $status" }
        status == 200
    }

    private fun requestFor(access: Access): AbstractMockHttpServletRequestBuilder<*> {
        val (method, _) = access.endpoint.split(" ")
        if (access.endpoint.startsWith("POST /chat/attachment")) {
            return attachment()
        }
        val path = if (ATTACHMENT in access.path) access.path.replace(ATTACHMENT, sentAttachment().toString()) else access.path
        val body = if (access.body == CODE) call(User.PATIENT.uid, request(HttpMethod.GET, "$HOST/office/patient/registrationcode")).contentAsString else access.body
        val request = request(HttpMethod.valueOf(method), HOST + path)
        return if (body == null) request else request.contentType(MediaType.APPLICATION_JSON).content(body)
    }

    private fun attachment() = multipart("$HOST/chat/attachment/1")
        .file(MockMultipartFile("file", "Befund.pdf", "application/pdf", byteArrayOf(1)))
        .param("message", "Mein Befund")

    private fun sentAttachment(): Long {
        call(User.PATIENT.uid, attachment())
        return messages.findAll().single { it.chatAttachmentPresent == true }.id!!
    }

    private fun <T : Any> undoAfterwards(action: () -> T): T =
        TransactionTemplate(transactions).apply { propagationBehavior = TransactionDefinition.PROPAGATION_REQUIRES_NEW }
            .execute { transaction ->
                transaction.setRollbackOnly()
                action()
            }!!

    companion object {
        @JvmStatic
        fun table() = ACCESS
    }
}
