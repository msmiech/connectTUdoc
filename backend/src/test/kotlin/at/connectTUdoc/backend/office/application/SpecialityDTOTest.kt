package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.Speciality
import at.connectTUdoc.backend.utils.AbstractDTOTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class SpecialityDTOTest : AbstractDTOTest() {

    @Test
    fun convertToDto_Correct() {
        val specialityDTO = modelMapper.map(TestUtilsMedConnect.getSingleSpeciality(), SpecialityDTO::class.java)
        assertEquals(specialityDTO, TestUtilsMedConnect.getSingleSpecialityDTO())
    }

    @Test
    fun convertToEntity_Correct() {
         assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleSpecialityDTO(), Speciality::class.java), TestUtilsMedConnect.getSingleSpeciality())
    }
}
