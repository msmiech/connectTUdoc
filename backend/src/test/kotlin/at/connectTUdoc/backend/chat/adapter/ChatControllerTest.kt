package at.connectTUdoc.backend.chat.adapter

import at.connectTUdoc.backend.chat.application.ChatMessageDTO
import at.connectTUdoc.backend.common.application.NotificationService
import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.common.application.UserNotAuthenticatedException
import at.connectTUdoc.backend.utils.AbstractWebTest
import java.io.FileInputStream
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders

private const val URI_CREATE_MESSAGE_WITH_ATTACHMENT = "/chat/attachment/"
private const val URI_GET_MESSAGE_WITH_ATTACHMENT = "/chat/attachment/"
private const val URI_CREATE_SIMPLE_MESSAGE = "/chat/message/"
private const val URI_GET_ALL_CHATTHREADS = "/chat/thread"
private const val URI_GET_CHATTHREAD_BY_ID = "/chat/thread/"
private const val URI_GET_CHATTHREAD_BY_OFFICE_ID = "/chat/officeThread/"
private const val URI_GET_ALL_MESSAGES_BY_THREAD_ID = "/chat/message/"
private const val PATH_ATTACHMENT_MESSAGE_PARAM_NAME = "message"
private const val UID_FOR_PATIENT_WITH_ID_1 = "test-patient-01"
private const val UID_FOR_PATIENT_WITH_ID_2 = "test-patient-02"
private const val UID_FOR_MEDICALWORKER_WITH_ID_1 = "test-staff-01"

/**
 * This class contains the office controller web testing cases
 */
class ChatControllerTest : AbstractWebTest() {

    @MockitoBean
    private lateinit var authentication: Authentication

    @MockitoBean
    private lateinit var securityContext: SecurityContext

    @MockitoBean
    private lateinit var notificationService: NotificationService

    // get File from resource
    @Value("classpath:Test.png")
    private lateinit var testImage: Resource

    @Value("\${file.upload-dir}")
    private lateinit var uploadDir: String

    @Test
    fun getAllChatMessagesByThreadId_shouldReturn6Messages() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_1)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_ALL_MESSAGES_BY_THREAD_ID + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":1,"patientMessage":true,"senderUid":null,"chatThread":{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},"createDateTime":"2017-02-11 08:11","message":"Mir geht es nicht gut!","chatAttachment":null,"chatAttachmentPresent":false},{"id":2,"patientMessage":false,"senderUid":null,"chatThread":{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},"createDateTime":"2017-02-11 11:01","message":"Was fehlt Ihnen denn","chatAttachment":null,"chatAttachmentPresent":false},{"id":3,"patientMessage":true,"senderUid":null,"chatThread":{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},"createDateTime":"2017-02-11 12:12","message":"Bauchschmerzen","chatAttachment":null,"chatAttachmentPresent":false},{"id":4,"patientMessage":false,"senderUid":null,"chatThread":{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},"createDateTime":"2017-02-11 13:07","message":"Ok, ich werde schauen was ich tun kann.","chatAttachment":null,"chatAttachmentPresent":false},{"id":5,"patientMessage":true,"senderUid":null,"chatThread":{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},"createDateTime":"2017-02-11 13:34","message":"Vielen Dank!","chatAttachment":null,"chatAttachmentPresent":false},{"id":6,"patientMessage":false,"senderUid":null,"chatThread":{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},"createDateTime":"2017-02-11 13:50","message":"Nehmen sie einmal taeglich XYZ","chatAttachment":null,"chatAttachmentPresent":false}]""", content)
    }

    @Test
    fun getAllChatMessagesByThreadId_shouldThrowResourceNotFoundException() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_ALL_MESSAGES_BY_THREAD_ID + 5874
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun getChatThreadByOfficeID_shouldReturnChatThreadWithId2() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_CHATTHREAD_BY_OFFICE_ID + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""{"id":2,"patient":{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0}""", content)
    }

    @Test
    fun getChatThreadByOfficeID_shouldThrowResourceNotFoundExceptionWithCode404() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_CHATTHREAD_BY_OFFICE_ID + 3456
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun getChatThreadByOfficeID_shouldThrowResourceNotFoundExceptionWrongPatient() {
        given(authentication.name).willReturn(UID_FOR_MEDICALWORKER_WITH_ID_1)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_CHATTHREAD_BY_OFFICE_ID + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
        assertEquals("Kein Patient mit der ID: test-staff-01 gespeichert.",
            mvcResult.resolvedException!!.message)
    }

    @Test
    fun getChatThreadById_shouldReturnChatThreadWithId1() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_1)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_CHATTHREAD_BY_ID + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""{"id":1,"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0}""", content)
    }

    @Test
    fun getChatThreadById_shouldThrowResourceNotFoundExceptionWithCode404() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_GET_CHATTHREAD_BY_ID + 45895
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun findAllChatThreads_shouldReturnTwoChatThreads() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_ALL_CHATTHREADS)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":2,"patient":{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":0},{"id":16,"patient":{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},"office":{"id":3,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":3,"street":"Herzgasse","number":"10","door":"6","floor":"6","place":"Vienna","zip":1100,"city":"Vienna","country":"Austria"},"email":"psycho@farma.example","officehours":[{"id":11,"beginTime":"08:00","endTime":"13:00","daytype":"MONTAG"},{"id":12,"beginTime":"08:00","endTime":"13:00","daytype":"DIENSTAG"},{"id":13,"beginTime":"08:00","endTime":"13:00","daytype":"MITTWOCH"},{"id":14,"beginTime":"08:00","endTime":"13:00","daytype":"DONNERSTAG"},{"id":15,"beginTime":"08:00","endTime":"13:00","daytype":"FREITAG"}],"officeWorkers":[{"id":5,"uid":"test-staff-05","preTitle":"","firstName":"Manuel","lastName":"Meister","posTitle":"Dr.","eMail":"manuel.meister@dracu.example","specialities":[{"id":5,"specialityName":"Technician"}],"type":"DOCTOR"}]},"unreadMessages":0}]""",
            content)
    }

    @Test
    fun findAllChatThreads_shouldThrowUserNotAuthenticatedException() {
        given(authentication.name).willReturn("asdkljdfg0afglk")
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_ALL_CHATTHREADS)).andReturn()

        assertEquals(401, mvcResult.response.status)
        assertEquals(UserNotAuthenticatedException::class.java, mvcResult.resolvedException!!.javaClass)
        assertEquals("Kein Benutzer verzeichnet mit der uid asdkljdfg0afglk !",
            mvcResult.resolvedException!!.message)
    }

    @Test
    fun createThread_onlyStaffLearnsWhetherAPatientExists() {
        assertEquals(404, createThreadWithUnknownPatient(UID_FOR_MEDICALWORKER_WITH_ID_1))
        assertEquals(401, createThreadWithUnknownPatient("stranger"))
    }

    private fun createThreadWithUnknownPatient(uid: String): Int {
        given(authentication.name).willReturn(uid)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
        return mvc.perform(MockMvcRequestBuilders.post(URI_GET_ALL_CHATTHREADS)
            .contentType(MediaType.APPLICATION_JSON).content("999")).andReturn().response.status
    }

    @Test
    fun createSimpleMessage_shouldCreateANewSimpleMessage() {
        val compareText = "Hugo wird es bringen"

        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_CREATE_SIMPLE_MESSAGE + 2

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(uri)
            .contentType(MediaType.APPLICATION_JSON).content(compareText)).andReturn()

        val status = mvcResult.response.status

        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        val chatMessageDTO = mapFromJson(content, ChatMessageDTO::class.java)
        chatMessageDTO.createDateTime = null // cause static comparison over a time is not possible

        assertEquals("""{"id":142,"patientMessage":true,"senderUid":"test-patient-02","chatThread":{"id":2,"patient":{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":1},"createDateTime":null,"message":"Hugo wird es bringen","chatAttachment":null,"chatAttachmentPresent":false}""",
            mapToJson(chatMessageDTO))
    }

    @Test
    fun createSimpleMessage_shouldThrowResourceNotFoundExceptionWrongThreadId() {
        val compareText = "Hugo wird es bringen"

        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_CREATE_SIMPLE_MESSAGE + 1

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(uri)
            .contentType(MediaType.APPLICATION_JSON).content(compareText)).andReturn()

        val status = mvcResult.response.status

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun createSimpleMessage_shouldThrowResourceNotFoundExceptionWithCode404() {
        val compareText = "Hugo wird es bringen"

        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_CREATE_SIMPLE_MESSAGE + 1985

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(uri)
            .contentType(MediaType.APPLICATION_JSON).content(compareText)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun createSimpleMessage_shouldThrowResourceNotFoundExceptionWrongUser() {
        val compareText = "Hugo wird es bringen"

        given(authentication.name).willReturn("kajdfkasldoef")
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val uri = URI_CREATE_SIMPLE_MESSAGE + 1

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(uri)
            .contentType(MediaType.APPLICATION_JSON).content(compareText)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
        assertEquals("Kein Chat mit der ID 1 gefunden!",
            mvcResult.resolvedException!!.message)
    }

    @Test
    fun createChatMessageWithAttachment_shouldWorkWithoutError() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val compareText = "Message mit Upload"
        val fileName = "Test.png"

        // get File from resource
        val input = FileInputStream(testImage.file)

        val file = MockMultipartFile(
            "file", // has to be named like requested from the controller!!!
            fileName,
            "image/png",
            input)

        val uri = URI_CREATE_MESSAGE_WITH_ATTACHMENT + 2

        val mvcResult = mvc.perform(MockMvcRequestBuilders.multipart(uri)
            .file(file)
            .param(PATH_ATTACHMENT_MESSAGE_PARAM_NAME, compareText)).andReturn()

        val status = mvcResult.response.status

        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        val chatMessageDTO = mapFromJson(content, ChatMessageDTO::class.java)
        chatMessageDTO.createDateTime = null // cause static comparison over a time is not possible
        val attachmentDTO = chatMessageDTO.chatAttachment
        chatMessageDTO.chatAttachment = null

        assertEquals("""{"id":142,"patientMessage":true,"senderUid":"test-patient-02","chatThread":{"id":2,"patient":{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"unreadMessages":1},"createDateTime":null,"message":"Message mit Upload","chatAttachment":null,"chatAttachmentPresent":true}""",
            mapToJson(chatMessageDTO))
        assertNull(attachmentDTO!!.fileContent)
    }

    @Test
    fun createChatMessageWithAttachment_shouldThrowResourceNotFoundExceptionWrongThreadId() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val compareText = "Message mit Upload"
        val fileName = "Test.png"

        val input = FileInputStream(testImage.file)
        val file = MockMultipartFile(
            "file", // has to be named like requested from the controller!!!
            fileName,
            "image/png",
            input)

        val uri = URI_CREATE_MESSAGE_WITH_ATTACHMENT + 1

        val mvcResult = mvc.perform(MockMvcRequestBuilders.multipart(uri)
            .file(file)
            .param(PATH_ATTACHMENT_MESSAGE_PARAM_NAME, compareText)).andReturn()

        val status = mvcResult.response.status

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun createChatMessageWithAttachment_shouldThrowResourceNotFoundExceptionWithCode404() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val compareText = "Message mit Upload"
        val fileName = "Test.png"

        // get File from resource
        val input = FileInputStream(testImage.file)

        val file = MockMultipartFile(
            "file", // has to be named like requested from the controller!!!
            fileName,
            "image/png",
            input)

        val uri = URI_CREATE_MESSAGE_WITH_ATTACHMENT + 2698

        val mvcResult = mvc.perform(MockMvcRequestBuilders.multipart(uri)
            .file(file)
            .param(PATH_ATTACHMENT_MESSAGE_PARAM_NAME, compareText)).andReturn()

        val status = mvcResult.response.status

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun getChatMessageWithAttachment_shouldWorkWithoutError() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val compareText = "Message mit Upload"
        val fileName = "Test.png"

        // get File from resource
        val input = FileInputStream(testImage.file)

        val file = MockMultipartFile(
            "file", // has to be named like requested from the controller!!!
            fileName,
            "image/png",
            input)

        var uri = URI_CREATE_MESSAGE_WITH_ATTACHMENT + 2

        var mvcResult = mvc.perform(MockMvcRequestBuilders.multipart(uri)
            .file(file)
            .param(PATH_ATTACHMENT_MESSAGE_PARAM_NAME, compareText)).andReturn()

        var status = mvcResult.response.status

        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        val chatMessageDTO = mapFromJson(content, ChatMessageDTO::class.java)

        assertEquals(chatMessageDTO.message, compareText)
        assertNotNull(chatMessageDTO.chatAttachment)
        assertTrue(chatMessageDTO.chatAttachment!!.fileName!!.contains(fileName))

        // load the attachment from the id
        uri = URI_GET_MESSAGE_WITH_ATTACHMENT + chatMessageDTO.id
        mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        status = mvcResult.response.status

        assertEquals(200, status)
        val contentByte = mvcResult.response.contentAsByteArray
        // original file content
        val compareContent = FileInputStream(testImage.file).readAllBytes()

        assertArrayEquals(compareContent
            , contentByte)
    }

    /** Part of SEC-04: the file of another chat stays as it is, whatever name the caller sends. */
    @Test
    fun createChatMessageWithAttachment_nameWithPathDoesNotReplaceFileOfOtherChat() {
        val otherChat = Files.createDirectories(Path.of(uploadDir, "9", "9"))
        val otherFile = Files.writeString(otherChat.resolve("report.txt"), "report of another patient")
        val fileName = "x/../../../9/9/report.txt"

        val message = sendAttachment(fileName, "attack")

        assertEquals("report of another patient", Files.readString(otherFile))
        assertEquals(fileName, message.chatAttachment!!.fileName)
        assertEquals("attack", mvc.perform(MockMvcRequestBuilders.get(URI_GET_MESSAGE_WITH_ATTACHMENT + message.id))
            .andReturn().response.contentAsString)
    }

    @Test
    fun getChatMessageWithAttachment_keepsQuotesInName() {
        val message = sendAttachment("the \"new\" report.txt", "content")

        val header = mvc.perform(MockMvcRequestBuilders.get(URI_GET_MESSAGE_WITH_ATTACHMENT + message.id))
            .andReturn().response.getHeader(HttpHeaders.CONTENT_DISPOSITION)

        assertEquals("the \"new\" report.txt", ContentDisposition.parse(header!!).filename)
    }

    private fun sendAttachment(fileName: String, content: String): ChatMessageDTO {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val result = mvc.perform(MockMvcRequestBuilders.multipart(URI_CREATE_MESSAGE_WITH_ATTACHMENT + 2)
            .file(MockMultipartFile("file", fileName, "text/plain", content.toByteArray()))
            .param(PATH_ATTACHMENT_MESSAGE_PARAM_NAME, "with file")).andReturn()
        assertEquals(200, result.response.status)
        return mapFromJson(result.response.contentAsString, ChatMessageDTO::class.java)
    }

    @Test
    fun getChatMessageWithAttachment_shouldThrowResourceNotFoundException() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        // load the attachment from the id
        val uri = URI_GET_MESSAGE_WITH_ATTACHMENT + 9999

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }
}
