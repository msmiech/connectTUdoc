package at.connectTUdoc.backend.dto

import at.connectTUdoc.backend.dto.abstracts.AbstractDTOTest
import at.connectTUdoc.backend.model.ChatMessage
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class ChatMessageDTOTest : AbstractDTOTest() {

    @Test
    fun convertEntityToDto_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getMessageEarlier(), ChatMessageDTO::class.java), TestUtilsMedConnect.getMessageEarlierDTO())
    }

    @Test
    fun convertDtoToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getMessageEarlierDTO(), ChatMessage::class.java), TestUtilsMedConnect.getMessageEarlier())
    }

    @Test
    fun convertEntityToDto_False() {
        assertNotEquals(modelMapper.map(TestUtilsMedConnect.getMessageEarlier(), ChatMessageDTO::class.java), TestUtilsMedConnect.getMessageLaterDTO())
    }

    @Test
    fun convertDtoToEntity_False() {
        assertNotEquals(modelMapper.map(TestUtilsMedConnect.getMessageEarlierDTO(), ChatMessage::class.java), TestUtilsMedConnect.getMessageLater())
    }
}
