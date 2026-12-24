package at.connectTUdoc.backend.dto

import at.connectTUdoc.backend.dto.abstracts.AbstractDTOTest
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class ChatThreadDTOTest : AbstractDTOTest() {

    @Test
    fun convertEntityToDto_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getChatThread1(), ChatThreadDTO::class.java), TestUtilsMedConnect.getChatThread1DTO())
    }

    @Test
    fun convertDtoToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getChatThread1DTO(), ChatThread::class.java), TestUtilsMedConnect.getChatThread1())
    }

    @Test
    fun convertEntityToDto_False() {
        assertNotEquals(modelMapper.map(TestUtilsMedConnect.getChatThread1(), ChatThreadDTO::class.java), TestUtilsMedConnect.getChatThread2DTO())
    }

    @Test
    fun convertDtoToEntity_False() {
        assertNotEquals(modelMapper.map(TestUtilsMedConnect.getChatThread1DTO(), ChatThread::class.java), TestUtilsMedConnect.getChatThread2())
    }
}
