package at.connectTUdoc.backend.repository

import at.connectTUdoc.backend.dao.MedicineRepository
import at.connectTUdoc.backend.utils.FreshTables
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.context.annotation.Import

/**
 * This class contains the test cases for the repository tests for the specific class and the database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
class MedicineRepositoryTest {
    @Autowired
    private lateinit var medicineRepository: MedicineRepository

    @Test
    fun findById_shouldReturnOneMedicine() {
      val medicine = medicineRepository.findById("1329497").orElse(null)
      assertEquals(medicine.id, "1329497")
      assertEquals(medicine.name, "Seractil forte 400mg-Filmtabletten")
    }

    @Test
    fun findById_shouldFindNoMedicine() {
        val medicine = medicineRepository.findById("1329496").orElse(null)
        assertNull(medicine)
    }
}
