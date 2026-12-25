package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.MedicalWorker
import at.connectTUdoc.backend.utils.AbstractDTOTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class MedicalWorkerDTOTest : AbstractDTOTest() {

    @Test
    fun convertToDto_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleMedicalWorker(), MedicalWorkerDTO::class.java), TestUtilsMedConnect.getSingleMedicalWorkerDTO())
    }

    @Test
    fun convertToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleMedicalWorkerDTO(), MedicalWorker::class.java), TestUtilsMedConnect.getSingleMedicalWorker())
    }
}
