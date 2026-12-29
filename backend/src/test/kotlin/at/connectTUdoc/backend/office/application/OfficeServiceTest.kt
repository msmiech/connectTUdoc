package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import at.connectTUdoc.backend.chat.application.ChatThreadRepository
import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.office.domain.MedicalWorker
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.office.domain.RegistrationCode
import at.connectTUdoc.backend.patient.application.PatientDTO
import at.connectTUdoc.backend.patient.application.PatientRepository
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import java.time.Instant
import java.util.Optional
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.any
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willDoNothing
import org.mockito.Mockito.verify
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import org.springframework.web.server.ResponseStatusException

private const val TEST_OFFICE_NAME = "Hugo"
private const val STAFF_UID = "uid7" // works at the office of the test objects

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@SpringJUnitConfig(OfficeServiceImpl::class, ModelMapper::class)
class OfficeServiceTest {

    @Autowired
    private lateinit var officeService: OfficeService

    @Autowired
    private lateinit var modelMapper: ModelMapper

    @MockitoBean
    private lateinit var specialityRepository: SpecialityRepository

    @MockitoBean
    private lateinit var appointmentRepository: AppointmentRepository

    @MockitoBean
    private lateinit var medicalWorkerRepository: MedicalWorkerRepository

    @MockitoBean
    private lateinit var officeRepository: OfficeRepository

    @MockitoBean
    private lateinit var patientRepository: PatientRepository

    @MockitoBean
    private lateinit var registrationCodeRepository: RegistrationCodeRepository

    @MockitoBean
    private lateinit var chatThreadRepository: ChatThreadRepository

    private lateinit var medicalWorkerDTO: MedicalWorkerDTO
    private lateinit var medNotFoundDTO: MedicalWorkerDTO
    private lateinit var officeDTO: OfficeDTO
    private lateinit var officeDTOS: List<OfficeDTO>
    private lateinit var offices: List<Office>
    private lateinit var patientDTO: PatientDTO

    @BeforeEach
    fun setUP() {
        medicalWorkerDTO = TestUtilsMedConnect.getSingleMedicalWorkerDTO()
        medNotFoundDTO = MedicalWorkerDTO()
        officeDTO = TestUtilsMedConnect.getSingleOfficeDTO()
        patientDTO = TestUtilsMedConnect.getPatient1DTO()

        officeDTOS = modelMapper.map(TestUtilsMedConnect.getOffices(1), Array<OfficeDTO>::class.java).asList()
        officeDTOS[0].name = TEST_OFFICE_NAME
        offices = modelMapper.map(officeDTOS, Array<Office>::class.java).asList()
        given(officeRepository.findAll())
            .willReturn(offices)

        given(officeRepository.findOfficesByName(TEST_OFFICE_NAME))
            .willReturn(offices)

        given(officeRepository.findOfficesByName(""))
            .willThrow(ResourceNotFoundException("No such office"))

        given(officeRepository.findOfficeByOfficeWorkersContaining(modelMapper.map(medicalWorkerDTO, MedicalWorker::class.java)))
            .willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))

        given(officeRepository.findOfficeByOfficeWorkersContaining(modelMapper.map(medNotFoundDTO, MedicalWorker::class.java)))
            .willReturn(Optional.empty())
    }

    @Test
    fun findAllOffices_FindOneOffice() {
        val foundOffices = officeService.findAllOffices()

        assertEquals(foundOffices, officeDTOS)
    }

    @Test
    fun findOfficeByName_FindOfficeWithNameHugo() {
        val officesByName = officeService.findOfficesByName(TEST_OFFICE_NAME)

        assertNotNull(officesByName)
        assertEquals(officesByName, officeDTOS)
    }

    @Test
    fun findOfficeByName_shouldThrowResourceNotFoundException() {
        assertThrows<ResourceNotFoundException> { officeService.findOfficesByName("") }
    }

    @Test
    fun findOfficeByMedicalWorker_FindOfficeWithTestMedicalWorker() {
        val res = officeService.findOfficeByMedicalWorker(TestUtilsMedConnect.getSingleMedicalWorkerDTO())

        assertEquals(res, TestUtilsMedConnect.getSingleOfficeDTO())
    }

    @Test
    fun findOfficeByMedicalWorker_shouldThrowResourceNotFoundException() {
        assertThrows<ResourceNotFoundException> { officeService.findOfficeByMedicalWorker(MedicalWorkerDTO()) }
    }

    @Test
    fun getOfficesByPatient_shouldReturnAllOfficesOfPatient() {
        given(officeRepository.findOfficesByOfficePatientsContaining(TestUtilsMedConnect.getPatient1())).willReturn(offices)

        val foundOffices = officeService.getOfficesByPatient(patientDTO)

        assertEquals(foundOffices, officeDTOS)
    }

    @Test
    fun getOfficesByPatient_shouldReturnEmptyListIfPatientHasNoOffices() {
        given(officeRepository.findOfficesByOfficePatientsContaining(any())).willReturn(emptyList())

        val foundOffices = officeService.getOfficesByPatient(patientDTO)

        assertEquals(0, foundOffices.size)
    }

    @Test
    fun getOfficesByPatient_shouldThrowIllegalArgumentExceptionIfPatientIsNull() {
        assertThrows<IllegalArgumentException> { officeService.getOfficesByPatient(null) }
    }

    @Test
    fun getUnconfirmedPatients_shouldThrowResourceNotFoundException() {
        given(officeRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.getUnconfirmedPatients(17L, STAFF_UID) }
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn1Patients() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.getUnconfirmedPatients(TestUtilsMedConnect.getSingleOffice())).willReturn(listOf(TestUtilsMedConnect.getPatient1()))
        val patients = officeService.getUnconfirmedPatients(5L, STAFF_UID)

        assertEquals(patients.size, 1)
        assertEquals(patients[0], TestUtilsMedConnect.getPatient1DTO())
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn2Patients() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.getUnconfirmedPatients(TestUtilsMedConnect.getSingleOffice())).willReturn(listOf(TestUtilsMedConnect.getPatient1(), TestUtilsMedConnect.getPatient2()))
        val patients = officeService.getUnconfirmedPatients(5L, STAFF_UID)

        assertEquals(patients.size, 2)
        assertEquals(patients[0], TestUtilsMedConnect.getPatient1DTO())
        assertEquals(patients[1], TestUtilsMedConnect.getPatient2DTO())
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn0Patients() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.getUnconfirmedPatients(TestUtilsMedConnect.getSingleOffice())).willReturn(emptyList())
        val patients = officeService.getUnconfirmedPatients(5L, STAFF_UID)

        assertEquals(patients.size, 0)
    }

    @Test
    fun addPatientToOffice_shouldThrowResourceNotFoundExceptionForOffice() {
        given(officeRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.addPatientToOffice(17L, 17L, RegistrationCodeDTO(), STAFF_UID) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResourceNotFoundExceptionForPatient() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.addPatientToOffice(5L, 17L, RegistrationCodeDTO(), STAFF_UID) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResourceNotFoundExceptionDueToMissingRegistrationCode() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        given(registrationCodeRepository.findByPatientId(17L)).willReturn(null)

        assertThrows<ResourceNotFoundException> { officeService.addPatientToOffice(5L, 17L, RegistrationCodeDTO(12345678), STAFF_UID) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResponseStatusExceptionDueToExpiredCode() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val code = RegistrationCode(17L, Instant.now().minusSeconds(301))
        given(registrationCodeRepository.findByPatientId(17L)).willReturn(code)

        assertThrows<ResponseStatusException> { officeService.addPatientToOffice(5L, 17L, RegistrationCodeDTO(code.code), STAFF_UID) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResponseStatusExceptionDueToWrongRegistrationCode() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val code = RegistrationCode(17L, Instant.now())
        given(registrationCodeRepository.findByPatientId(17L)).willReturn(code)

        assertThrows<ResponseStatusException> { officeService.addPatientToOffice(5L, 17L, RegistrationCodeDTO(code.code - 1), STAFF_UID) }
        assertEquals(1, code.attempts)
    }

    @Test
    fun addPatientToOffice_shouldAddNewPatient() {
        val office = TestUtilsMedConnect.getSingleOffice()
        val patient = TestUtilsMedConnect.getPatient1()
        val code = RegistrationCode(17L, Instant.now())
        given(officeRepository.findById(5L)).willReturn(Optional.of(office))
        given(patientRepository.findById(17L)).willReturn(Optional.of(patient))
        given(registrationCodeRepository.findByPatientId(17L)).willReturn(code)

        officeService.addPatientToOffice(5L, 17L, RegistrationCodeDTO(code.code), STAFF_UID)

        assertTrue(patient in office.officePatients!!)
        verify(registrationCodeRepository).delete(code)
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldThrowResourceNotFoundExceptionForOffice() {
        given(officeRepository.findById(17L)).willReturn(Optional.empty())
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.deleteAppointmentsByOfficeANDPatient(17L, 17L, STAFF_UID) }
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldThrowResourceNotFoundExceptionForPatient() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.deleteAppointmentsByOfficeANDPatient(5L, 17L, STAFF_UID) }
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldDeleteOneAppointment() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        willDoNothing().given(appointmentRepository).deleteAppointmentByOfficeAndPatient(TestUtilsMedConnect.getSingleOffice(), TestUtilsMedConnect.getPatient1())
        officeService.deleteAppointmentsByOfficeANDPatient(5L, 17L, STAFF_UID)
    }
    @Test
    fun getRegistrationCode_shouldThrowResourceNotFoundException() {
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.getRegistrationCode(17L) }
    }

    @Test
    fun getRegistrationCode_shouldCreateNewRegistrationCode() {
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        given(registrationCodeRepository.save(any<RegistrationCode>())).willAnswer { it.getArgument(0) }

        assertEquals(8, officeService.getRegistrationCode(17L).code.toString().length)
    }
}
