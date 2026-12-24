package at.connectTUdoc.backend.repository

import at.connectTUdoc.backend.dao.ChatMessageRepository
import at.connectTUdoc.backend.dao.ChatThreadRepository
import at.connectTUdoc.backend.dao.OfficeRepository
import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.model.*
import at.connectTUdoc.backend.model.ChatMessage
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.model.Office
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.utils.FreshTables
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import
import org.springframework.core.io.Resource
import org.springframework.test.annotation.DirtiesContext

/**
 * This class contains the test cases for the repository tests for the specific class and the database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ChatMessageRepositoryTest {
    private lateinit var chatMessage1: ChatMessage
    private lateinit var chatMessage2: ChatMessage
    private lateinit var chatMessage3: ChatMessage

    private lateinit var chatThread1: ChatThread
    private lateinit var chatThread2: ChatThread
    private lateinit var chatThread3: ChatThread

    private lateinit var office1: Office
    private lateinit var office2: Office
    private lateinit var patient1: Patient
    private lateinit var patient2: Patient

    @Autowired
    private lateinit var chatMessageRepository: ChatMessageRepository

    @Autowired
    private lateinit var chatThreadRepository: ChatThreadRepository

    @Autowired
    private lateinit var patientRepository: PatientRepository

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    // get File from resource
    @Value("classpath:Test.png")
    private lateinit var testImage: Resource

    @BeforeEach
    fun setUP() {
        chatMessage1 = TestUtilsMedConnect.getMessageEarlier()
        chatMessage2 = TestUtilsMedConnect.getMessageLater()
        chatMessage3 = TestUtilsMedConnect.getOtherMessage()

        chatThread1 = chatMessage1.chatThread!!
        chatThread2 = chatMessage3.chatThread!!
        chatThread3 = TestUtilsMedConnect.getChatThread1()
        chatThread3.id = 42L

        office1 = chatThread1.office!!
        office2 = chatThread2.office!!
        patient1 = chatThread1.patient!!
        patient2 = chatThread2.patient!!

        patientRepository.save(patient1)
        patientRepository.save(patient2)
        officeRepository.save(office1)
        officeRepository.save(office2)
        chatThreadRepository.save(chatThread1)
        chatThreadRepository.save(chatThread2)

        chatMessageRepository.save(chatMessage2)
        chatMessageRepository.save(chatMessage3)
        chatMessageRepository.save(chatMessage1)
    }

    @Test
    fun findAllByChatThreadOrderByCreateDateTimeAsc_shouldReturnChatMessageFromSize5() {
        val result = chatMessageRepository.findAllByChatThreadOrderByCreateDateTimeAsc(chatThread1)

        assertEquals(5, result.size)
    }

    @Test
    fun findAllByChatThreadOrderByCreateDateTimeAsc_shouldReturnChatMessages4() {
        val result = chatMessageRepository.findAllByChatThreadOrderByCreateDateTimeAsc(chatThread2)

        assertEquals(4, result.size)
    }

    @Test
    fun findAllByChatThreadOrderByCreateDateTimeAsc_shouldReturnEmptyList() {
        val result = chatMessageRepository.findAllByChatThreadOrderByCreateDateTimeAsc(chatThread3)

        assertEquals(0, result.size)
    }
}
