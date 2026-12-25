package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.utils.AbstractDTOTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class OfficeDTOTest : AbstractDTOTest() {

    @Test
    fun convertToDto_Correct() {
        val officeDTO = modelMapper.map(TestUtilsMedConnect.getSingleOffice(), OfficeDTO::class.java)
        assertEquals(officeDTO, TestUtilsMedConnect.getSingleOfficeDTO())
    }

    @Test
    fun convertToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleOfficeDTO(), Office::class.java), TestUtilsMedConnect.getSingleOffice())
    }
}
