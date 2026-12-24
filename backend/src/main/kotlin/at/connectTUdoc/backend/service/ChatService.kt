package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.ChatAttachmentDTO
import at.connectTUdoc.backend.dto.ChatMessageDTO
import at.connectTUdoc.backend.dto.ChatThreadDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import java.io.IOException

/**
 * Chats between a patient and an office.
 *
 * Functions with a `uid` only work for that patient and the staff of that office.
 * For everyone else, the chat does not exist.
 */
interface ChatService {

    fun createThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO

    @Throws(IOException::class)
    fun createMessage(message: String, threadId: Long, uid: String, chatAttachment: ChatAttachmentDTO?): ChatMessageDTO

    fun findChatThreadById(threadId: Long, uid: String): ChatThreadDTO

    /** Oldest first. Attachments come without their content. Marks the messages as read if the office asks. */
    @Throws(IOException::class)
    fun findAllChatMessagesByThreadID(threadId: Long, uid: String): List<ChatMessageDTO>

    fun findAllChatThreads(patient: PatientDTO): List<ChatThreadDTO>

    fun findAllChatThreads(office: OfficeDTO): List<ChatThreadDTO>

    fun findChatThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO

    /** Includes the content of the attachment. */
    @Throws(IOException::class)
    fun findChatMessageById(messageId: Long, uid: String): ChatMessageDTO
}
