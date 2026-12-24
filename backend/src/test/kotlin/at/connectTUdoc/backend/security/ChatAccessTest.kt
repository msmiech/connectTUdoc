package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.dao.ChatMessageRepository
import at.connectTUdoc.backend.dao.ChatThreadRepository
import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.service.FirebaseService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.mockito.ArgumentMatchers.anyString
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.mock.web.MockMultipartFile
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext

// In the test data, this chat is between patient 1 and office 1
private const val CHAT = 1L
private const val PATIENT = "test-patient-01"
private const val DOCTOR = "test-staff-01"
private const val ASSISTANT = "test-staff-02"

private const val OTHER_PATIENT = "test-patient-02" // of the same office
private const val STAFF_ELSEWHERE = "test-staff-03" // patient 1 is also registered at their office
private const val UNKNOWN_USER = "unknown"

private val participants = listOf(PATIENT, DOCTOR, ASSISTANT)
private val outsiders = listOf(OTHER_PATIENT, STAFF_ELSEWHERE, UNKNOWN_USER)

/**
 * SEC-04: only the patient and the staff of the office can use a chat.
 * Requests go through the real security filter chain. Only Firebase itself is replaced: the token is the user's ID.
 */
@SpringBootTest(classes = [BackendApplication::class])
@Transactional
class ChatAccessTest {

    @Autowired
    private lateinit var context: WebApplicationContext

    @Autowired
    private lateinit var threads: ChatThreadRepository

    @Autowired
    private lateinit var messages: ChatMessageRepository

    @Autowired
    private lateinit var patients: PatientRepository

    @MockitoBean
    private lateinit var firebase: FirebaseService
    private lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply<DefaultMockMvcBuilder>(springSecurity()).build()
        given(firebase.getUserIdFromIdToken(anyString())).willAnswer { it.getArgument<String>(0) }
    }

    @Test
    fun chat_isOnlyReadableForParticipants() = assertOnlyForParticipants { get("$HOST/chat/thread/$it") }

    @Test
    fun messages_areOnlyReadableForParticipants() = assertOnlyForParticipants { get("$HOST/chat/message/$it") }

    @Test
    fun messages_canOnlyBeWrittenByParticipants() = assertOnlyForParticipants { writeMessage(it) }

    @Test
    fun attachments_canOnlyBeSentByParticipants() = assertOnlyForParticipants { sendAttachment(it) }

    @Test
    fun attachments_areOnlyReadableForParticipants() {
        assertEquals(200, call(PATIENT, sendAttachment(CHAT)).status)
        val withAttachment = messages.findAll().single { it.chatAttachmentPresent == true }.id!!

        assertOnlyForParticipants(existing = withAttachment) { get("$HOST/chat/attachment/$it") }
    }

    @Test
    fun outsiders_leaveNoTrace() {
        val chat = threads.findById(CHAT).get()
        chat.unreadMessages = 3
        threads.saveAndFlush(chat)
        val messagesBefore = messages.count()

        for (user in outsiders) {
            call(user, get("$HOST/chat/message/$CHAT"))
            call(user, writeMessage(CHAT))
        }

        assertEquals(3, threads.findById(CHAT).get().unreadMessages)
        assertEquals(messagesBefore, messages.count())
    }

    @Test
    fun staff_opensChatsOnlyWithPatientsOfTheirOffice() {
        // Patient 3 is not registered at office 1, patient 999 does not exist
        assertEquals(200, call(DOCTOR, openChatWith(1)).status)
        assertEquals(404, call(DOCTOR, openChatWith(999)).status)
        assertEquals(404, call(DOCTOR, openChatWith(3)).status)
    }

    @Test
    fun staff_answersForTheOffice_evenIfAlsoAPatient() {
        patients.saveAndFlush(Patient().apply { uid = DOCTOR })

        assertEquals(200, call(DOCTOR, writeMessage(CHAT)).status)

        assertEquals(false, messages.findAll().single { it.senderUid == DOCTOR }.patientMessage)
    }

    /** Outsiders get the same answer as for a [missing] record, so they do not learn what exists. */
    private fun assertOnlyForParticipants(existing: Long = CHAT, missing: Long = 9999, request: (Long) -> AbstractMockHttpServletRequestBuilder<*>) = assertAll(
        participants.map { user -> { assertEquals(200, call(user, request(existing)).status, "$user is a participant") } } +
            outsiders.map { user ->
                {
                    val refused = call(user, request(existing))
                    val notFound = call(user, request(missing))
                    assertEquals(404, refused.status, "$user is not a participant")
                    assertEquals(notFound.status to notFound.errorMessage, refused.status to refused.errorMessage, "$user learns that it exists")
                    assertEquals("", refused.contentAsString)
                }
            }
    )

    private fun call(user: String, request: AbstractMockHttpServletRequestBuilder<*>): MockHttpServletResponse =
        mvc.perform(request.header("X-Firebase-Auth", user)).andReturn().response

    private fun writeMessage(chat: Long) = post("$HOST/chat/message/$chat").contentType(MediaType.APPLICATION_JSON).content("Hallo")

    private fun sendAttachment(chat: Long) = multipart("$HOST/chat/attachment/$chat")
        .file(MockMultipartFile("file", "Befund.pdf", "application/pdf", byteArrayOf(1, 2, 3)))
        .param("message", "Mein Befund")

    private fun openChatWith(patient: Long) = post("$HOST/chat/thread").contentType(MediaType.APPLICATION_JSON).content("$patient")

    private companion object {
        const val HOST = "https://localhost"
    }
}
