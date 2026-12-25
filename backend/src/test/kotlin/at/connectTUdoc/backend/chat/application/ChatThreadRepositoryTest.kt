package at.connectTUdoc.backend.chat.application

import at.connectTUdoc.backend.chat.domain.ChatThread
import at.connectTUdoc.backend.office.application.OfficeRepository
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.application.PatientRepository
import at.connectTUdoc.backend.patient.domain.Patient
import at.connectTUdoc.backend.utils.FreshTables
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import
import org.springframework.test.annotation.DirtiesContext

/**
 * This class contains the test cases for the repository tests for the specific class and the database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ChatThreadRepositoryTest {
    private lateinit var chatThread1: ChatThread
    private lateinit var chatThread2: ChatThread

    private lateinit var office: Office
    private lateinit var otherOffice: Office
    private lateinit var patient1: Patient
    private lateinit var patient2: Patient
    private lateinit var otherPatient: Patient

    @Autowired
    private lateinit var chatThreadRepository: ChatThreadRepository

    @Autowired
    private lateinit var patientRepository: PatientRepository

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    @BeforeEach
    fun setUP() {
        chatThread1 = TestUtilsMedConnect.getChatThread1()
        chatThread2 = TestUtilsMedConnect.getChatThread2()

        office = chatThread1.office!!
        otherOffice = TestUtilsMedConnect.getSingleOffice()
        otherOffice.id = 42L
        otherOffice.address!!.id = 42L
        patient1 = chatThread1.patient!!
        patient2 = chatThread2.patient!!
        otherPatient = TestUtilsMedConnect.getPatient1()
        otherPatient.id = 101010L

        patientRepository.save(patient1)
        patientRepository.save(patient2)
        officeRepository.save(office)
        officeRepository.save(otherOffice)
        chatThreadRepository.save(chatThread1)
        chatThreadRepository.save(chatThread2)
    }

    @Test
    fun findAllByOffice_shouldReturnBothChatThreads() {
        val result = chatThreadRepository.findAllByOffice(office)

        assertEquals(2, result.size)
        assertEquals(result[0].id, chatThread1.id)
        assertEquals(result[1].id, chatThread2.id)
        assertEquals(result[0].office!!.id, office.id)
        assertEquals(result[1].office!!.id, office.id)
        assertEquals(result[0].patient!!.id, patient1.id)
        assertEquals(result[1].patient!!.id, patient2.id)
    }

    @Test
    fun findAllByOffice_shouldReturnEmptyList() {
        val result = chatThreadRepository.findAllByOffice(otherOffice)

        assertEquals(0, result.size)
    }

    @Test
    fun findAllByPatient_shouldReturnChatThread1() {
        val result = chatThreadRepository.findAllByPatient(patient1)

        assertEquals(1, result.size)
        assertEquals(result[0].id, chatThread1.id)
        assertEquals(result[0].office!!.id, office.id)
        assertEquals(result[0].patient!!.id, patient1.id)
    }

    @Test
    fun findAllByPatient_shouldReturnChatThread2() {
        val result = chatThreadRepository.findAllByPatient(patient2)

        assertEquals(1, result.size)
        assertEquals(result[0].id, chatThread2.id)
        assertEquals(result[0].office!!.id, office.id)
        assertEquals(result[0].patient!!.id, patient2.id)
    }

    @Test
    fun findAllByPatient_shouldReturnEmptyList() {
        val result = chatThreadRepository.findAllByPatient(otherPatient)

        assertEquals(0, result.size)
    }

    @Test
    fun findFirstByPatientAndOfficeOrderById_shouldReturnChatThread1() {
        val result = chatThreadRepository.findFirstByPatientAndOfficeOrderById(patient1, office)!!

        assertEquals(result.id, chatThread1.id)
        assertEquals(result.office!!.id, office.id)
        assertEquals(result.patient!!.id, patient1.id)
    }

    @Test
    fun findFirstByPatientAndOfficeOrderById_shouldReturnChatThread2() {
        val result = chatThreadRepository.findFirstByPatientAndOfficeOrderById(patient2, office)!!

        assertEquals(result.id, chatThread2.id)
        assertEquals(result.office!!.id, office.id)
        assertEquals(result.patient!!.id, patient2.id)
    }

    @Test
    fun findFirstByPatientAndOfficeOrderById_shouldReturnNullWrongOffice() {
        val result = chatThreadRepository.findFirstByPatientAndOfficeOrderById(patient1, otherOffice)

        assertNull(result)
    }

    @Test
    fun findFirstByPatientAndOfficeOrderById_shouldReturnNullWrongPatient() {
        val result = chatThreadRepository.findFirstByPatientAndOfficeOrderById(otherPatient, office)

        assertNull(result)
    }
}
