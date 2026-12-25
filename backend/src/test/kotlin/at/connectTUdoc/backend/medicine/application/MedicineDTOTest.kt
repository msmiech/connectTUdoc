package at.connectTUdoc.backend.medicine.application

import at.connectTUdoc.backend.medicine.domain.Medicine
import at.connectTUdoc.backend.utils.AbstractDTOTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class MedicineDTOTest : AbstractDTOTest() {

    @Test
    fun convertEntityToDto_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleMedicine(), MedicineDTO::class.java), TestUtilsMedConnect.getSingleMedicineDTO())
    }

    @Test
    fun convertDtoToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleMedicineDTO(), Medicine::class.java), TestUtilsMedConnect.getSingleMedicine())
    }
}
