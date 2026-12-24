package at.connectTUdoc.backend.dto

import at.connectTUdoc.backend.dto.abstracts.AbstractDTOTest
import at.connectTUdoc.backend.model.OfficeHour
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class OfficeHourDTOTest : AbstractDTOTest() {

    @Test
    fun convertToDto_Correct() {
        val officeHourDTO = modelMapper.map(TestUtilsMedConnect.getSingleOfficeHour(), OfficeHourDTO::class.java)
        assertEquals(officeHourDTO, TestUtilsMedConnect.getSingleOfficeHourDTO())
    }

    @Test
    fun convertToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleOfficeHourDTO(), OfficeHour::class.java), TestUtilsMedConnect.getSingleOfficeHour())
    }
}
