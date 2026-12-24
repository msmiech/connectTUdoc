package at.connectTUdoc.backend.dto;

import at.connectTUdoc.backend.dto.abstracts.AbstractDTOTest;
import at.connectTUdoc.backend.model.Office;
import at.connectTUdoc.backend.utils.TestUtilsMedConnect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * This test class contains the test cases for the specific DTO
 */
public class OfficeDTOTest extends AbstractDTOTest {

    @Test
    public void convertToDto_Correct() {
        OfficeDTO officeDTO = modelMapper.map(TestUtilsMedConnect.getSingleOffice(), OfficeDTO.class);
        assertEquals(officeDTO, TestUtilsMedConnect.getSingleOfficeDTO());
    }

    @Test
    public void convertToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleOfficeDTO(), Office.class), TestUtilsMedConnect.getSingleOffice());
    }
}
