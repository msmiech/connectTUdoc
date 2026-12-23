package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.ChatAttachmentDTO
import at.connectTUdoc.backend.dto.ChatMessageDTO
import at.connectTUdoc.backend.dto.ChatThreadDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import java.io.IOException

/** Chats between a patient and an office. */
interface ChatService {

    fun createThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO

    /** @param patientMessage true if the patient wrote the message, false if the office did */
    @Throws(IOException::class)
    fun createMessage(message: String, threadId: Long, patientMessage: Boolean, senderUid: String, chatAttachment: ChatAttachmentDTO?): ChatMessageDTO

    fun getChatThreadByThreadID(threadId: Long): ChatThreadDTO

    /** Oldest first. Attachments come without their content. */
    @Throws(IOException::class)
    fun findAllChatMessagesByThreadID(threadId: Long): List<ChatMessageDTO>

    fun findAllChatThreads(patient: PatientDTO): List<ChatThreadDTO>

    fun findAllChatThreads(office: OfficeDTO): List<ChatThreadDTO>

    fun findChatThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO

    /** Includes the content of the attachment. */
    @Throws(IOException::class)
    fun findChatMessageById(messageId: Long): ChatMessageDTO

    fun increaseUnreadMessagesByChatThreadID(threadId: Long)

    fun setZeroUnreadMessagesByChatThreadID(threadId: Long)
}
