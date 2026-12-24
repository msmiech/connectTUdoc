package at.connectTUdoc.backend.service;

import at.connectTUdoc.backend.dao.MedicineRepository;
import at.connectTUdoc.backend.dto.MedicineDTO;
import at.connectTUdoc.backend.service.impl.MedicineServiceImpl;
import at.connectTUdoc.backend.utils.TestUtilsMedConnect;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Bean;
import at.connectTUdoc.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@ExtendWith(SpringExtension.class)
public class MedicineServiceTest {
    @TestConfiguration
    static class MedicineServiceTestContextConfiguration {

        @Bean
        public MedicineService medicineService() {
            return new MedicineServiceImpl();
        }

        @Bean
        public ModelMapper modelMapper() {
            return new ModelMapper();
        }

    }

    @Autowired
    MedicineService medicineService;

    @Autowired
    ModelMapper modelMapper;

    @MockitoBean
    private MedicineRepository medicineRepository;

    @Test
    public void getMedicineById_shouldReturnMedicine() {
        Mockito.when(medicineRepository.findById(TestUtilsMedConnect.getSingleMedicine().getId())).thenReturn(Optional.of(TestUtilsMedConnect.getSingleMedicine()));

        MedicineDTO medicineDTO = medicineService.getMedicineById(TestUtilsMedConnect.getSingleMedicine().getId());

        Assertions.assertEquals(TestUtilsMedConnect.getSingleMedicineDTO().getId(), medicineDTO.getId());
        Assertions.assertEquals(TestUtilsMedConnect.getSingleMedicineDTO().getName(), medicineDTO.getName());
    }

    @Test
    public void findPatientByUid_shoulThrowResourceNotFoundExceptionIfNoPatientFound() {
        Mockito.when(medicineRepository.findById(TestUtilsMedConnect.getSingleMedicine().getId() + "4")).thenReturn(Optional.empty());

        Assertions.assertThrows(ResourceNotFoundException.class, () -> medicineService.getMedicineById(TestUtilsMedConnect.getSingleMedicine().getId() + "4"));
    }

}
