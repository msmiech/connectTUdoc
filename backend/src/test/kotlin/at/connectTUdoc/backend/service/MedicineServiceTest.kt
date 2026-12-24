package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dao.MedicineRepository
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.service.impl.MedicineServiceImpl
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import java.util.Optional
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.BDDMockito.given
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@SpringJUnitConfig(MedicineServiceImpl::class, ModelMapper::class)
class MedicineServiceTest {
    @Autowired
    private lateinit var medicineService: MedicineService

    @Autowired
    private lateinit var modelMapper: ModelMapper

    @MockitoBean
    private lateinit var medicineRepository: MedicineRepository

    @Test
    fun getMedicineById_shouldReturnMedicine() {
        given(medicineRepository.findById(TestUtilsMedConnect.getSingleMedicine().id!!)).willReturn(Optional.of(TestUtilsMedConnect.getSingleMedicine()))

        val medicineDTO = medicineService.getMedicineById(TestUtilsMedConnect.getSingleMedicine().id!!)

        assertEquals(TestUtilsMedConnect.getSingleMedicineDTO().id, medicineDTO.id)
        assertEquals(TestUtilsMedConnect.getSingleMedicineDTO().name, medicineDTO.name)
    }

    @Test
    fun findPatientByUid_shoulThrowResourceNotFoundExceptionIfNoPatientFound() {
        given(medicineRepository.findById(TestUtilsMedConnect.getSingleMedicine().id + "4")).willReturn(Optional.empty())

        assertThrows<ResourceNotFoundException> { medicineService.getMedicineById(TestUtilsMedConnect.getSingleMedicine().id + "4") }
    }
}
