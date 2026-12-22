package at.connectTUdoc.backend;

import at.connectTUdoc.backend.controller.*;
import at.connectTUdoc.backend.dto.*;
import at.connectTUdoc.backend.repository.*;
import at.connectTUdoc.backend.service.*;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import static junit.framework.TestCase.assertTrue;

/**
 * This class contains the test suite for all tests of the backend
 */
@Ignore
@RunWith(Suite.class)
@Suite.SuiteClasses({
        MedicineRepositoryTest.class,
        OfficeRepositoryTest.class,
        MedicalWorkerRepositoryTest.class,
        PatientRepositoryTest.class,
        AppointmentRepositoryTest.class,

        MedicineServiceTest.class,
        AppointmentServiceTest.class,
        ChatMessageRepositoryTest.class,
        ChatThreadRepositoryTest.class,

        OfficeServiceTest.class,
        FirebaseServiceTest.class,
        PatientServiceTest.class,

        MedicineDTOTest.class,
        AddressDTOTest.class,
        AppointmentDTOTest.class,
        ChatMessageDTOTest.class,
        ChatThreadDTOTest.class,
        MedicalWorkerDTOTest.class,
        OfficeDTOTest.class,
        OfficeHourDTOTest.class,
        SpecialityDTOTest.class,

        MedicineControllerTest.class,
        OfficeControllerTest.class,
        PatientControllerTest.class,
        ChatControllerTest.class,
        AppointmentControllerTest.class
})
public class BackendApplicationTests {

    @Test
    public void contextLoads() {
        assertTrue(true);
    }

}
