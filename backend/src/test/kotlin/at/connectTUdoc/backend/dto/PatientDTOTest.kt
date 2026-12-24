package at.connectTUdoc.backend.dto

import at.connectTUdoc.backend.dto.abstracts.AbstractDTOTest
import at.connectTUdoc.backend.model.Patient
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class PatientDTOTest : AbstractDTOTest() {

    @Test
    fun convertToDto_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getPatient1(), PatientDTO::class.java), TestUtilsMedConnect.getPatient1DTO())
    }

    @Test
    fun convertToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getPatient1DTO(), Patient::class.java), TestUtilsMedConnect.getPatient1())
    }
}
