package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.dao.ChatMessageRepository
import at.connectTUdoc.backend.dao.ChatThreadRepository
import at.connectTUdoc.backend.dto.ChatAttachmentDTO
import at.connectTUdoc.backend.dto.ChatMessageDTO
import at.connectTUdoc.backend.dto.ChatThreadDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.ChatMessage
import at.connectTUdoc.backend.model.ChatRole
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.service.ChatService
import at.connectTUdoc.backend.service.FileStorageService
import java.io.IOException
import java.time.LocalDateTime
import java.util.UUID
import org.modelmapper.ModelMapper
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class ChatServiceImpl(
    private val chatMessageRepository: ChatMessageRepository,
    private val chatThreadRepository: ChatThreadRepository,
    private val modelMapper: ModelMapper,
    private val fileStorageService: FileStorageService
) : ChatService {

    /** FR-05: there is one chat for a patient and an office. If it exists, it stays. */
    override fun createThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO =
        modelMapper.mapTo(findThread(patient, office) ?: chatThreadRepository.save(ChatThread(modelMapper.mapTo(patient), modelMapper.mapTo(office))))

    @Throws(IOException::class)
    override fun createMessage(message: String, threadId: Long, uid: String, chatAttachment: ChatAttachmentDTO?): ChatMessageDTO {
        val (chatThread, role) = findThread(threadId, uid)
        if (chatAttachment?.hasNameAndContent() == false) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Die Datei ist leer oder hat keinen Namen.")
        }
        chatThread.unreadMessages++
        chatThreadRepository.save(chatThread)

        val attachmentPath = if (chatAttachment == null) "" else store(chatAttachment, chatThread)
        val fromPatient = role == ChatRole.PATIENT
        val chatMessage = ChatMessage(fromPatient, uid, chatThread, LocalDateTime.now(), message, attachmentPath, chatAttachment != null)
        chatMessage.attachmentName = chatAttachment?.fileName
        return toDto(chatMessageRepository.save(chatMessage), withContent = false)
    }

    override fun findChatThreadById(threadId: Long, uid: String): ChatThreadDTO = modelMapper.mapTo(findThread(threadId, uid).first)

    @Throws(IOException::class)
    override fun findAllChatMessagesByThreadID(threadId: Long, uid: String): List<ChatMessageDTO> {
        val (chatThread, role) = findThread(threadId, uid)
        if (role == ChatRole.OFFICE) {
            chatThread.unreadMessages = 0
            chatThreadRepository.save(chatThread)
        }
        return chatMessageRepository.findAllByChatThreadOrderByCreateDateTimeAsc(chatThread).map { toDto(it, withContent = false) }
    }

    private fun toDto(chatMessage: ChatMessage, withContent: Boolean): ChatMessageDTO {
        val dto = modelMapper.mapTo<ChatMessageDTO>(chatMessage)
        val path = chatMessage.chatAttachment
        if (!path.isNullOrEmpty()) {
            val file = fileStorageService.loadFileAsResource(path)
            dto.chatAttachment = ChatAttachmentDTO().apply {
                fileName = chatMessage.attachmentName
                fileType = fileName?.takeIf { '.' in it }?.substringAfter('.')
                if (withContent) {
                    fileContent = file.contentAsByteArray
                }
            }
        }
        return dto
    }

    override fun findAllChatThreads(patient: PatientDTO): List<ChatThreadDTO> =
        modelMapper.mapAll(chatThreadRepository.findAllByPatient(modelMapper.mapTo(patient)))

    override fun findAllChatThreads(office: OfficeDTO): List<ChatThreadDTO> =
        modelMapper.mapAll(chatThreadRepository.findAllByOffice(modelMapper.mapTo(office)))

    override fun findChatThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO =
        modelMapper.mapTo(findThread(patient, office) ?: throw ResourceNotFoundException("Kein Chat mit dieser Praxis gefunden!"))

    private fun findThread(patient: PatientDTO, office: OfficeDTO): ChatThread? =
        chatThreadRepository.findFirstByPatientAndOfficeOrderById(modelMapper.mapTo(patient), modelMapper.mapTo(office))

    @Throws(IOException::class)
    override fun findChatMessageById(messageId: Long, uid: String): ChatMessageDTO {
        val message = chatMessageRepository.findByIdOrNull(messageId)?.takeIf { it.chatThread?.roleOf(uid) != null }
            ?: throw ResourceNotFoundException("Keine Nachricht mit der ID $messageId gefunden!")
        return toDto(message, withContent = true)
    }

    /** The path contains nothing that the caller can choose. */
    private fun store(attachment: ChatAttachmentDTO, chatThread: ChatThread): String {
        val path = "${chatThread.office!!.id}/${chatThread.id}/${UUID.randomUUID()}"
        fileStorageService.storeFile(path, attachment.fileContent!!)
        return path
    }

    /** A chat that exists but is closed to this user gives the same answer as one that does not exist. */
    private fun findThread(threadId: Long, uid: String): Pair<ChatThread, ChatRole> {
        val chatThread = chatThreadRepository.findByIdOrNull(threadId)
        val role = chatThread?.roleOf(uid) ?: throw ResourceNotFoundException("Kein Chat mit der ID $threadId gefunden!")
        return chatThread to role
    }
}
