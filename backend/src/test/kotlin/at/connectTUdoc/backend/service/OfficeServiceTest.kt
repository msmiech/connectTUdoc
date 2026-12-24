package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dao.*
import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.dto.RegistrationCodeDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.model.MedicalWorker
import at.connectTUdoc.backend.model.Office
import at.connectTUdoc.backend.service.impl.MedicalWorkerServiceImpl
import at.connectTUdoc.backend.service.impl.OfficeServiceImpl
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import java.time.LocalDateTime
import java.util.Optional
import java.util.concurrent.ConcurrentHashMap
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.any
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willDoNothing
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import org.springframework.web.server.ResponseStatusException

private const val TEST_OFFICE_NAME = "Hugo"

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@SpringJUnitConfig
class OfficeServiceTest {

    @TestConfiguration
    @Import(OfficeServiceImpl::class, MedicalWorkerServiceImpl::class, ModelMapper::class)
    class Configuration {
        @Bean
        fun registration() = ConcurrentHashMap<Long, RegistrationCodeDTO>()
    }

    @Autowired
    private lateinit var officeService: OfficeService

    @Autowired
    private lateinit var registration: ConcurrentHashMap<Long, RegistrationCodeDTO>

    @Autowired
    private lateinit var medicalWorkerService: MedicalWorkerService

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

        given(medicalWorkerRepository.save(modelMapper.map(medicalWorkerDTO, MedicalWorker::class.java)))
            .willReturn(modelMapper.map(medicalWorkerDTO, MedicalWorker::class.java))

        given(medicalWorkerRepository.findAll())
            .willReturn(TestUtilsMedConnect.getMedicalWorkers(1))

        given(officeRepository.save(modelMapper.map(officeDTO, Office::class.java)))
            .willReturn(modelMapper.map(officeDTO, Office::class.java))

        officeDTOS = modelMapper.map(TestUtilsMedConnect.getOffices(1), Array<OfficeDTO>::class.java).asList()
        officeDTOS[0].name = TEST_OFFICE_NAME
        offices = modelMapper.map(officeDTOS, Array<Office>::class.java).asList()
        given(officeRepository.findAll())
            .willReturn(offices)

        given(officeRepository.findOfficesByName(TEST_OFFICE_NAME))
            .willReturn(offices)

        given(officeRepository.findOfficesByName(""))
            .willThrow(ResourceNotFoundException())

        given(officeRepository.findOfficeByOfficeWorkersContaining(modelMapper.map(medicalWorkerDTO, MedicalWorker::class.java)))
            .willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))

        given(officeRepository.findOfficeByOfficeWorkersContaining(modelMapper.map(medNotFoundDTO, MedicalWorker::class.java)))
            .willReturn(Optional.empty())
    }

    @Test
    fun createMedicalWorker_InsertNewMedicalWorker() {
        val med = medicalWorkerService.createMedicalWorker(medicalWorkerDTO)

        assertEquals(med, medicalWorkerDTO)
    }

    @Test
    fun createOffice_InsertNewOffice() {
        val resOfficeDTO = officeService.createOffice(officeDTO)

        assertEquals(resOfficeDTO, TestUtilsMedConnect.getSingleOfficeDTO())
    }

    @Test
    fun createOffice_shouldRaiseIllegalArgumentException() {
        assertThrows<IllegalArgumentException> { officeService.createOffice(null) }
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
        assertThrows<ResourceNotFoundException> { officeService.getUnconfirmedPatients(17L) }
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn1Patients() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.getUnconfirmedPatients(TestUtilsMedConnect.getSingleOffice())).willReturn(listOf(TestUtilsMedConnect.getPatient1()))
        val patients = officeService.getUnconfirmedPatients(5L)

        assertEquals(patients.size, 1)
        assertEquals(patients[0], TestUtilsMedConnect.getPatient1DTO())
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn2Patients() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.getUnconfirmedPatients(TestUtilsMedConnect.getSingleOffice())).willReturn(listOf(TestUtilsMedConnect.getPatient1(), TestUtilsMedConnect.getPatient2()))
        val patients = officeService.getUnconfirmedPatients(5L)

        assertEquals(patients.size, 2)
        assertEquals(patients[0], TestUtilsMedConnect.getPatient1DTO())
        assertEquals(patients[1], TestUtilsMedConnect.getPatient2DTO())
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn0Patients() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.getUnconfirmedPatients(TestUtilsMedConnect.getSingleOffice())).willReturn(emptyList())
        val patients = officeService.getUnconfirmedPatients(5L)

        assertEquals(patients.size, 0)
    }

    @Test
    fun addPatientToOffice_shouldThrowResourceNotFoundExceptionForOffice() {
        val codeDTO = RegistrationCodeDTO()
        given(officeRepository.findById(17L)).willReturn(Optional.empty())
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        registration.put(17L, codeDTO)
        assertThrows<ResourceNotFoundException> { officeService.addPatientToOffice(17L, 17L, RegistrationCodeDTO()) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResourceNotFoundExceptionForPatient() {
        val codeDTO = RegistrationCodeDTO()
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        registration.put(17L, codeDTO)
        assertThrows<ResourceNotFoundException> { officeService.addPatientToOffice(5L, 17L, RegistrationCodeDTO()) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResourceNotFoundExceptionDueToMissingRegistrationCode() {
        val codeDTO = RegistrationCodeDTO()
        val office = TestUtilsMedConnect.getSingleOffice()
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val chatThread = ChatThread(TestUtilsMedConnect.getPatient1(), TestUtilsMedConnect.getSingleOffice())
        given(chatThreadRepository.save(chatThread)).willReturn(chatThread)
        office.addOfficePatient(TestUtilsMedConnect.getPatient1())

        assertThrows<ResourceNotFoundException> { officeService.addPatientToOffice(5L, 17L, codeDTO) }
    }

    @Test
    fun addPatientToOffice_shouldThrowResponseStatusExceptionDueToExpiredCode() {
        val codeDTO = RegistrationCodeDTO()
        val codeDTO2 = RegistrationCodeDTO()
        codeDTO.expire = LocalDateTime.now().minusMinutes(5)
        codeDTO2.code = codeDTO.code
        val office = TestUtilsMedConnect.getSingleOffice()
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val chatThread = ChatThread(TestUtilsMedConnect.getPatient1(), TestUtilsMedConnect.getSingleOffice())
        given(chatThreadRepository.save(chatThread)).willReturn(chatThread)
        office.addOfficePatient(TestUtilsMedConnect.getPatient1())
        registration.put(17L, codeDTO)

        assertThrows<ResponseStatusException> { officeService.addPatientToOffice(5L, 17L, codeDTO2) }
        assertNull(registration.get(17L))
    }

    @Test
    fun addPatientToOffice_shouldThrowResponseStatusExceptionDueToWrongRegistrationCode() {
        val codeDTO = RegistrationCodeDTO()
        val codeDTO2 = RegistrationCodeDTO()
        codeDTO2.code = codeDTO.code!! - 1
        val office = TestUtilsMedConnect.getSingleOffice()
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val chatThread = ChatThread(TestUtilsMedConnect.getPatient1(), TestUtilsMedConnect.getSingleOffice())
        given(chatThreadRepository.save(chatThread)).willReturn(chatThread)
        office.addOfficePatient(TestUtilsMedConnect.getPatient1())
        registration.put(17L, codeDTO)

        assertThrows<ResponseStatusException> { officeService.addPatientToOffice(5L, 17L, codeDTO2) }
    }

    @Test
    fun addPatientToOffice_shouldAddNewPatient() {
        val codeDTO = RegistrationCodeDTO()
        val office = TestUtilsMedConnect.getSingleOffice()
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val chatThread = ChatThread(TestUtilsMedConnect.getPatient1(), TestUtilsMedConnect.getSingleOffice())
        given(chatThreadRepository.save(chatThread)).willReturn(chatThread)
        registration.put(17L, codeDTO)
        office.addOfficePatient(TestUtilsMedConnect.getPatient1())

        given(officeRepository.save(office)).willReturn(office)
        officeService.addPatientToOffice(5L, 17L, codeDTO)
        assertNull(registration.get(17L))
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldThrowResourceNotFoundExceptionForOffice() {
        given(officeRepository.findById(17L)).willReturn(Optional.empty())
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.deleteAppointmentsByOfficeANDPatient(17L, 17L) }
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldThrowResourceNotFoundExceptionForPatient() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.deleteAppointmentsByOfficeANDPatient(5L, 17L) }
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldDeleteOneAppointment() {
        given(officeRepository.findById(5L)).willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        willDoNothing().given(appointmentRepository).deleteAppointmentByOfficeAndPatient(TestUtilsMedConnect.getSingleOffice(), TestUtilsMedConnect.getPatient1())
        officeService.deleteAppointmentsByOfficeANDPatient(5L, 17L)
    }
    @Test
    fun getRegistrationCode_shouldThrowResourceNotFoundException() {
        given(patientRepository.findById(17L)).willReturn(Optional.empty())
        assertThrows<ResourceNotFoundException> { officeService.getRegistrationCode(17L) }
    }

    @Test
    fun getRegistrationCode_shouldCreateNewRegistrationCode() {
        given(patientRepository.findById(17L)).willReturn(Optional.of(TestUtilsMedConnect.getPatient1()))
        val codeDTO = officeService.getRegistrationCode(17L)

        assertEquals(registration.get(17L), codeDTO)
    }
}
