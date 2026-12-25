package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.Address
import at.connectTUdoc.backend.utils.AbstractDTOTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class AddressDTOTest : AbstractDTOTest() {

    @Test
    fun convertEntityToDto_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleAddress(), AddressDTO::class.java), TestUtilsMedConnect.getSingleAddressDTO())
    }

    @Test
    fun convertDtoToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleAddressDTO(), Address::class.java), TestUtilsMedConnect.getSingleAddress())
    }
}
