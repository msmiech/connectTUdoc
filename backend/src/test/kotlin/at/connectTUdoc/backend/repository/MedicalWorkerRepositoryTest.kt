package at.connectTUdoc.backend.repository;

import at.connectTUdoc.backend.utils.FreshTables;
import org.springframework.context.annotation.Import;
import at.connectTUdoc.backend.dao.MedicalWorkerRepository;
import at.connectTUdoc.backend.model.MedicalWorker;
import at.connectTUdoc.backend.utils.TestUtilsMedConnect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE;

/**
 * This class contains the test cases for the repository tests of medical worker database transactions
 */
@AutoConfigureTestDatabase(replace = NONE)
@Import(FreshTables.class)
@DataJpaTest(showSql = false)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class MedicalWorkerRepositoryTest {

    @Autowired
    private MedicalWorkerRepository workerRepository;

    private MedicalWorker medicalWorker;

    @BeforeEach
    public void setUP() {
        medicalWorker = TestUtilsMedConnect.getSingleMedicalWorker();
    }

    @Test
    public void createMedicalWorker_InsertMedicalWorkerIntoDatabase() {
        MedicalWorker createdMW = workerRepository.save(medicalWorker);

        assertEquals(createdMW, medicalWorker);
    }
}
