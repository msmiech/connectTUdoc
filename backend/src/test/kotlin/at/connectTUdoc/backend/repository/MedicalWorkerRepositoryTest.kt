package at.connectTUdoc.backend.repository

import at.connectTUdoc.backend.dao.MedicalWorkerRepository
import at.connectTUdoc.backend.model.MedicalWorker
import at.connectTUdoc.backend.utils.FreshTables
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import
import org.springframework.test.annotation.DirtiesContext

/**
 * This class contains the test cases for the repository tests of medical worker database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MedicalWorkerRepositoryTest {

    @Autowired
    private lateinit var workerRepository: MedicalWorkerRepository

    private lateinit var medicalWorker: MedicalWorker

    @BeforeEach
    fun setUP() {
        medicalWorker = TestUtilsMedConnect.getSingleMedicalWorker()
    }

    @Test
    fun createMedicalWorker_InsertMedicalWorkerIntoDatabase() {
        val createdMW = workerRepository.save(medicalWorker)

        assertEquals(createdMW, medicalWorker)
    }
}
