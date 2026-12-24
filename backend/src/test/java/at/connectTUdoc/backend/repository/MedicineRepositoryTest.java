package at.connectTUdoc.backend.repository;

import at.connectTUdoc.backend.utils.FreshTables;
import org.springframework.context.annotation.Import;
import at.connectTUdoc.backend.dao.MedicineRepository;
import at.connectTUdoc.backend.model.Medicine;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE;

/**
 * This class contains the test cases for the repository tests for the specific class and the database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables.class)
@DataJpaTest(showSql = false)
public class MedicineRepositoryTest {
    @Autowired
    private MedicineRepository medicineRepository;

    @Test
    public void findById_shouldReturnOneMedicine() {
      Medicine medicine = medicineRepository.findById("1329497").orElse(null);
      Assertions.assertEquals(medicine.getId(), "1329497");
      Assertions.assertEquals(medicine.getName(), "Seractil forte 400mg-Filmtabletten");
    }

    @Test
    public void findById_shouldFindNoMedicine() {
        Medicine medicine = medicineRepository.findById("1329496").orElse(null);
        Assertions.assertNull(medicine);
    }

}
