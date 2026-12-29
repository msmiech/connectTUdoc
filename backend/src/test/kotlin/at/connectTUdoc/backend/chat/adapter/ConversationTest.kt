package at.connectTUdoc.backend.chat.adapter

import at.connectTUdoc.backend.common.application.NotificationException
import at.connectTUdoc.backend.security.AbstractAccessTest
import at.connectTUdoc.backend.security.HOST
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.BDDMockito.willThrow
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post

// In the test data, this chat is between patient 1 and office 1
private const val CHAT = 1L
private const val PATIENT = "test-patient-01"
private const val DOCTOR = "test-staff-01"
private const val OTHER_PATIENT = "test-patient-02"

private const val DEVICES_OF_PATIENT = "test-patient-01"
private const val DEVICES_OF_OFFICE = "office-1"

/** FR-05, FR-06, FR-07: a patient and an office talk to each other. */
class ConversationTest : AbstractAccessTest() {

    @Test
    fun bothSides_readWhatTheOtherWrites() {
        write(PATIENT, "Guten Tag")
        write(DOCTOR, "Hallo")

        for (user in listOf(PATIENT, DOCTOR)) {
            val messages = call(user, get("$HOST/chat/message/$CHAT")).contentAsString
            val newest = Regex(""""message":"([^"]*)"""").findAll(messages).map { it.groupValues[1] }.toList().takeLast(2)
            assertEquals(listOf("Guten Tag", "Hallo"), newest, user)
        }
    }

    @Test
    fun attachment_reachesTheOtherSide() {
        val content = byteArrayOf(1, 2, 3)
        val sent = call(PATIENT, multipart("$HOST/chat/attachment/$CHAT")
            .file(MockMultipartFile("file", "Befund.pdf", "application/pdf", content)).param("message", "Mein Befund"))
        val id = Regex("""^\{"id":(\d+),""").find(sent.contentAsString)!!.groupValues[1]

        assertArrayEquals(content, call(DOCTOR, get("$HOST/chat/attachment/$id")).contentAsByteArray)
    }

    @Test
    fun messageOfPatient_notifiesTheOffice() {
        write(PATIENT, "Guten Tag")

        verify(notifications).sendNotification("Hans Mueller", "Neue Nachricht", "$CHAT", DEVICES_OF_OFFICE)
        verify(notifications).sendNotification("", "", "1", DEVICES_OF_PATIENT) // only refreshes the own devices
        verifyNoMoreInteractions(notifications)
    }

    @Test
    fun messageOfOffice_notifiesThePatient() {
        write(DOCTOR, "Hallo")

        verify(notifications).sendNotification("Praxis Dr. Mayer", "Neue Nachricht", "1", DEVICES_OF_PATIENT)
        verify(notifications).sendNotification("", "", "$CHAT", DEVICES_OF_OFFICE) // only refreshes the own devices
        verifyNoMoreInteractions(notifications)
    }

    @Test
    fun devices_onlyGetTheNotificationsOfTheirUser() {
        assertEquals(200, call(PATIENT, post("$HOST/patient/subscribe").json("phone")).status)
        assertEquals(200, call(DOCTOR, post("$HOST/office/subscribe").json("tablet")).status)

        verify(notifications).subscribeToTopic("phone", DEVICES_OF_PATIENT)
        verify(notifications).subscribeToTopic("tablet", DEVICES_OF_OFFICE)
        verifyNoMoreInteractions(notifications)
    }

    @Test
    fun refusedMessage_notifiesNobody() {
        assertEquals(404, call(OTHER_PATIENT, message("Hallo")).status)

        verifyNoInteractions(notifications)
    }

    @Test
    fun message_isSavedEvenIfTheNotificationFails() {
        willThrow(NotificationException(IllegalStateException("no connection")))
            .given(notifications).sendNotification(anyString(), anyString(), anyString(), anyString())

        write(PATIENT, "Guten Tag")
    }

    private fun write(user: String, text: String) = assertEquals(200, call(user, message(text)).status)

    private fun message(text: String) = post("$HOST/chat/message/$CHAT").json(text)

    private fun MockHttpServletRequestBuilder.json(body: String) =
        contentType(MediaType.APPLICATION_JSON).content(body)
}
