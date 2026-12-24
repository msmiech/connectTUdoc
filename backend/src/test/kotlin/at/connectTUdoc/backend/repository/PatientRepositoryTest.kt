package at.connectTUdoc.backend.repository

import at.connectTUdoc.backend.dao.OfficeRepository
import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.utils.FreshTables
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import
import org.springframework.test.annotation.DirtiesContext

private const val TEST_PATIENT1_UID = "987654321"
private const val TEST_PATIENT2_UID = "123456789"
private const val OTHER_UID = "111111111"

/**
 * This class contains the test cases for the repository tests for the specific class and the database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PatientRepositoryTest {

    private lateinit var testPatient1: Patient
    private lateinit var testPatient2: Patient

    @Autowired
    private lateinit var patientRepository: PatientRepository

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    @BeforeEach
    fun setUP() {
        testPatient1 = TestUtilsMedConnect.getPatient1()
        testPatient2 = TestUtilsMedConnect.getPatient2()
        patientRepository.save(testPatient1)
        patientRepository.save(testPatient2)
    }

    @Test
    fun findPatientByUid_shouldReturnPatientWithUid() {
        val result = patientRepository.findPatientByUid(TEST_PATIENT2_UID)!!

        assertEquals(testPatient2.uid, result.uid)
        assertEquals(testPatient2.svnr, result.svnr)
        assertEquals(testPatient2.firstName, result.firstName)
        assertEquals(testPatient2.lastName, result.lastName)
        assertEquals(testPatient2.geteMail(), result.geteMail())
    }

    @Test
    fun findPatientByUid_shouldReturnNullIfNoPatientFound() {
        val result = patientRepository.findPatientByUid(OTHER_UID)

        assertNull(result)
    }

    @Test
    fun existsByUid_shouldReturnTrueIfEntryExists() {
        assertTrue(patientRepository.existsByUid(TEST_PATIENT1_UID))
    }

    @Test
    fun existsByUid_shouldReturnFalseIfEntryDoesNotExist() {
        assertFalse(patientRepository.existsByUid(OTHER_UID))
    }

    @Test
    fun deletePatientByUid_shouldDeletePatientWithUid() {
        assertTrue(patientRepository.existsByUid(TEST_PATIENT1_UID))

        patientRepository.deletePatientByUid(TEST_PATIENT1_UID)

        assertFalse(patientRepository.existsByUid(TEST_PATIENT1_UID))
    }

    @Test
    fun deletePatientByUid_shouldNotDeletePatientIfNoPatientWithUidExists() {
        assertEquals(5, patientRepository.findAll().size)

        patientRepository.deletePatientByUid(OTHER_UID)

        assertEquals(5, patientRepository.findAll().size)
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn2Patients() {
        val office = officeRepository.getReferenceById(4L)

        val patients = patientRepository.getUnconfirmedPatients(office)

        assertEquals(patients.size, 2)
        assertEquals(patients[0], patientRepository.getReferenceById(2L))
        assertEquals(patients[1], patientRepository.getReferenceById(3L))
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn1Patients() {
        val office = officeRepository.getReferenceById(3L)

        val patients = patientRepository.getUnconfirmedPatients(office)

        assertEquals(patients.size, 1)
        assertEquals(patients[0], patientRepository.getReferenceById(3L))
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn0Patients() {
        val office = officeRepository.getReferenceById(1L)

        val patients = patientRepository.getUnconfirmedPatients(office)

        assertEquals(patients.size, 0)
    }
}
