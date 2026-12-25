package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.chat.application.ChatMessageRepository
import at.connectTUdoc.backend.chat.application.ChatThreadRepository
import at.connectTUdoc.backend.patient.application.PatientRepository
import at.connectTUdoc.backend.patient.domain.Patient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post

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

/** SEC-04: only the patient and the staff of the office can use a chat. */
class ChatAccessTest : AbstractAccessTest() {

    @Autowired
    private lateinit var threads: ChatThreadRepository

    @Autowired
    private lateinit var messages: ChatMessageRepository

    @Autowired
    private lateinit var patients: PatientRepository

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

        assertOnlyForParticipants(withAttachment) { get("$HOST/chat/attachment/$it") }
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

    private fun assertOnlyForParticipants(id: Long = CHAT, request: (Long) -> AbstractMockHttpServletRequestBuilder<*>) {
        assertAllowed(participants, id, request)
        assertHidden(outsiders, id, request)
    }

    private fun writeMessage(chat: Long) = post("$HOST/chat/message/$chat").contentType(MediaType.APPLICATION_JSON).content("Hallo")

    private fun sendAttachment(chat: Long) = multipart("$HOST/chat/attachment/$chat")
        .file(MockMultipartFile("file", "Befund.pdf", "application/pdf", byteArrayOf(1, 2, 3)))
        .param("message", "Mein Befund")

    private fun openChatWith(patient: Long) = post("$HOST/chat/thread").contentType(MediaType.APPLICATION_JSON).content("$patient")
}
