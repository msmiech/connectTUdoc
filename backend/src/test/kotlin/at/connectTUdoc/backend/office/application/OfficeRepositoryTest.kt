package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.office.domain.DayType
import at.connectTUdoc.backend.office.domain.MedWorkerType
import at.connectTUdoc.backend.office.domain.MedicalWorker
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.application.PatientRepository
import at.connectTUdoc.backend.utils.FreshTables
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import
import org.springframework.test.annotation.DirtiesContext

/**
 * This class contains the test cases for the repository tests of office database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OfficeRepositoryTest {

    @Autowired
    private lateinit var officeRepository: OfficeRepository

    @Autowired
    private lateinit var medicalWorkerRepository: MedicalWorkerRepository

    @Autowired
    private lateinit var patientRepository: PatientRepository

    private lateinit var office: Office

    @BeforeEach
    fun setUP() {
        office = TestUtilsMedConnect.getSingleOffice()
    }

    @Test
    fun createOffice_shouldCreateNewOffice() {
        val createdOffice = officeRepository.save(office)
        assertEquals(office, createdOffice)
    }

    @Test
    fun updateOffice_Correct() {
        val savedOffice = officeRepository.getReferenceById(1L)

        val officeHoursBefore = savedOffice.getOfficehours()!!.size

        // edit something
        savedOffice.phone = "77777"
        savedOffice.fax = "897452"
        savedOffice.getOfficehours()!!.add(TestUtilsMedConnect.getSingleOfficeHour("08:00", "10:00", DayType.FREITAG))
        savedOffice.email = "offices@transient.example"

        // Save
        officeRepository.save(savedOffice)
        // getSpecial one

        val edited = officeRepository.getReferenceById(savedOffice.id!!)

        assertEquals(edited.email, savedOffice.email)
        assertEquals(edited.phone, savedOffice.phone)
        assertEquals(edited.fax, savedOffice.fax)
        assertTrue(edited.getOfficehours()!!.size > officeHoursBefore)
    }

    @Test
    fun deleteOffice_shouldDeleteExistingOffice() {
        val foundOffice = officeRepository.findById(1L).orElse(null)
        assertNotNull(foundOffice)
        // delete
        officeRepository.deleteById(1L)

        // find them
        val findOffice = officeRepository.findById(1L).orElse(null)
        assertNull(findOffice)
    }

    @Test
    fun deleteOffice_shouldDeleteNothingIfOfficeDoesNotExist() {
        officeRepository.deleteById(20L)

        assertEquals(4, officeRepository.count())
    }

    @Test
    fun findOffice_ResourceNotFoundException() {
        val id = 20L

        // find them
        assertThrows<ResourceNotFoundException> { officeRepository.findById(id).orElseThrow { ResourceNotFoundException("Id not found") } }
    }

    @Test
    fun findOfficeById_shouldFindOfficeWithGivenId() {
        val foundById = officeRepository.findById(1L).orElse(null)

        assertNotNull(foundById)
    }

    @Test
    fun findOfficeByName_shouldFindOfficeWithGivenName() {
        val officesByName = officeRepository.findOfficesByName("Praxis Dr. Hubert")

        assertNotNull(officesByName)
        assertEquals(2, officesByName.size)
    }

    @Test
    fun findOfficeByName_shouldNotFindAnyOffices() {
        val officesByName = officeRepository.findOfficesByName("Dr. Dolittle")

        assertNotNull(officesByName)
        assertEquals(0, officesByName.size)
    }

    @Test
    fun findOfficeByMedicalWorker_FindMedicalWorker1() {
        var med1 = TestUtilsMedConnect.getSingleMedicalWorker()
        med1.id = 9890L
        med1.specialities = mutableListOf() // has to be unique
        val med2 = TestUtilsMedConnect.getSingleMedicalWorker()
        med2.id = 10980L
        med2.specialities = mutableListOf() // has to be unique
        val med3 = TestUtilsMedConnect.getSingleMedicalWorker()
        med3.id = 109780L
        med3.specialities = mutableListOf() // has to be unique
        val med4 = TestUtilsMedConnect.getSingleMedicalWorker()
        med4.id = 0L
        med4.specialities = mutableListOf() // has to be unique

        val office1 = TestUtilsMedConnect.getSingleOffice()
        office1.id = 1090L
        val office2 = TestUtilsMedConnect.getSingleOffice()
        office2.id = 1049L
        office2.address!!.id = 1049L

        var medicalWorkers = mutableListOf<MedicalWorker>()
        medicalWorkers.add(med1)
        medicalWorkers.add(med2)

        office1.officeWorkers = medicalWorkers

        medicalWorkers = mutableListOf()
        medicalWorkers.add(med3)
        medicalWorkers.add(med4)

        office2.officeWorkers = medicalWorkers

        val savedFirst = officeRepository.save(office1)
        val savedSecond = officeRepository.save(office2)

        // set ID of worker
        med1 = savedFirst.officeWorkers!![0]

        val opt = officeRepository.findOfficeByOfficeWorkersContaining(med1)

        var medicalWorkerOffice = Office()

        if (opt.isPresent()) {
            medicalWorkerOffice = opt.get()
        }

        assertEquals(savedFirst, medicalWorkerOffice)
        assertNotEquals(savedFirst, savedSecond)
    }

    @Test
    fun findOfficeByMedicalWorker_shouldNotFoundAnOffice() {
        val med1 = TestUtilsMedConnect.getSingleMedicalWorker()
        val med3 = TestUtilsMedConnect.getSingleMedicalWorker()

        val office1 = TestUtilsMedConnect.getSingleOffice()
        val office2 = TestUtilsMedConnect.getSingleOffice()

        var medicalWorkers = mutableListOf<MedicalWorker>()
        medicalWorkers.add(med1)

        office1.officeWorkers = medicalWorkers

        medicalWorkers = mutableListOf()
        medicalWorkers.add(med3)

        office2.officeWorkers = medicalWorkers

        val work = TestUtilsMedConnect.getSingleMedicalWorker()
        work.specialities = mutableListOf()
        work.type = MedWorkerType.ASSISTANT
        work.id = 9097L

        // Medical worker has to exist in the database!!!!
        val med5 = medicalWorkerRepository.save(work)

        val opt = officeRepository.findOfficeByOfficeWorkersContaining(med5)

        assertFalse(opt.isPresent())
    }

    @Test
    fun findOfficesByOfficePatientsIn_shouldFindAllOfficesOfPatient() {
        val patient = patientRepository.getReferenceById(2L)

        val patientOffices = officeRepository.findOfficesByOfficePatientsContaining(patient)

        assertNotNull(patientOffices)
        assertEquals(3, patientOffices.size)
    }

    @Test
    fun findOfficesByOfficePatientsIn_shouldReturnEmptyListIfPatientHasNoOffices() {
        val patient = patientRepository.getReferenceById(10L)

        val patientOffices = officeRepository.findOfficesByOfficePatientsContaining(patient)

        assertNotNull(patientOffices)
        assertEquals(0, patientOffices.size)
    }

    @Test
    fun findOfficesByOfficePatients_shouldFindNothingIfPatientIsNull() {
        assertTrue(officeRepository.findOfficesByOfficePatientsContaining(null).isEmpty())
    }
}
