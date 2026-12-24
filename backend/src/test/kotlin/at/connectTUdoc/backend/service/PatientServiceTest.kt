package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dao.PatientRepository
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.service.impl.PatientServiceImpl
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willDoNothing
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig

private const val TEST_PATIENT_UID = "987654321"
private const val OTHER_UID = "111111111"

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@SpringJUnitConfig(PatientServiceImpl::class, ModelMapper::class)
class PatientServiceTest {

    private val testPatient1 = TestUtilsMedConnect.getPatient1DTO()
    private val testPatient2 = TestUtilsMedConnect.getPatient2DTO()

    @Autowired
    private lateinit var patientService: PatientService

    @Autowired
    private lateinit var modelMapper: ModelMapper

    @MockitoBean
    private lateinit var patientRepository: PatientRepository

    @MockitoBean
    private lateinit var firebaseService: FirebaseService

    @Test
    fun findPatientByUidTest_shouldReturnPatientWithUid() {
        given(patientRepository.findPatientByUid(TEST_PATIENT_UID)).willReturn(modelMapper.map(testPatient1, Patient::class.java))

        val result = patientService.findPatientByUid(TEST_PATIENT_UID)

        assertEquals(testPatient1.uid, result.uid)
        assertEquals(testPatient1.svnr, result.svnr)
        assertEquals(testPatient1.firstName, result.firstName)
        assertEquals(testPatient1.lastName, result.lastName)
        assertEquals(testPatient1.eMail, result.eMail)
    }

    @Test
    fun findPatientByUid_shoulThrowResourceNotFoundExceptionIfNoPatientFound() {
        given(patientRepository.findPatientByUid(OTHER_UID)).willReturn(null)

        assertThrows<ResourceNotFoundException> { patientService.findPatientByUid(OTHER_UID) }
    }

    @Test
    fun existsByUid_shouldReturnTrueIfEntryExists() {
        given(patientRepository.existsByUid(TEST_PATIENT_UID)).willReturn(true)

        assertTrue(patientService.existsByUid(TEST_PATIENT_UID))
    }

    @Test
    fun existsByUid_shouldReturnFalseIfEntryDoesNotExist() {
        given(patientRepository.existsByUid(TEST_PATIENT_UID)).willReturn(false)

        assertFalse(patientService.existsByUid(OTHER_UID))
    }

    @Test
    fun createOrUpdatePatient_shouldReturnNewPatient() {
        given(patientRepository.save(modelMapper.map(testPatient2, Patient::class.java))).willReturn(modelMapper.map(testPatient2, Patient::class.java))

        val result = patientService.createOrUpdatePatient(testPatient2)

        assertEquals(testPatient2.uid, result.uid)
        assertEquals(testPatient2.svnr, result.svnr)
        assertEquals(testPatient2.firstName, result.firstName)
        assertEquals(testPatient2.lastName, result.lastName)
        assertEquals(testPatient2.eMail, result.eMail)
    }

    @Test
    fun createOrUpdatePatient_shouldThrowIllegealArgumentExceptionIfPatientIsNull() {
        assertThrows<IllegalArgumentException> { patientService.createOrUpdatePatient(null) }
    }

    //Currently this function tests only if no exception is thrown
    //Better way to test???
    @Test
    fun deletePatientByUid_shouldDeletePatientWithUid() {
        willDoNothing().given(patientRepository).deletePatientByUid(TEST_PATIENT_UID)

        patientService.deletePatientByUid(TEST_PATIENT_UID)
    }
}
