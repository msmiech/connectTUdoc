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
import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.service.ChatService
import at.connectTUdoc.backend.service.FileStorageService
import java.io.IOException
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.mock.web.MockMultipartFile
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class ChatServiceImpl : ChatService {

    private val attachmentTimeFormat = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")

    @Autowired
    private lateinit var chatMessageRepository: ChatMessageRepository

    @Autowired
    private lateinit var chatThreadRepository: ChatThreadRepository

    @Autowired
    private lateinit var modelMapper: ModelMapper

    @Autowired
    private lateinit var fileStorageService: FileStorageService

    override fun createThread(patient: PatientDTO, office: OfficeDTO): ChatThreadDTO =
        modelMapper.mapTo(chatThreadRepository.save(ChatThread(modelMapper.mapTo(patient), modelMapper.mapTo(office))))

    @Throws(IOException::class)
    override fun createMessage(message: String, threadId: Long, patientMessage: Boolean, senderUid: String, chatAttachment: ChatAttachmentDTO?): ChatMessageDTO {
        val chatThread = chatThreadRepository.findById(threadId).orElseThrow { chatConflict(threadId) }
        chatAttachment?.validate()
        val attachmentPath = if (chatAttachment == null) "" else store(chatAttachment, chatThread)
        val chatMessage = ChatMessage(patientMessage, senderUid, chatThread, LocalDateTime.now(), message, attachmentPath, chatAttachment != null)
        return toDto(chatMessageRepository.save(chatMessage), withContent = false)
    }

    override fun getChatThreadByThreadID(threadId: Long): ChatThreadDTO = modelMapper.mapTo(findThread(threadId))

    @Throws(IOException::class)
    override fun findAllChatMessagesByThreadID(threadId: Long): List<ChatMessageDTO> =
        chatMessageRepository.findAllByChatThreadOrderByCreateDateTimeAsc(findThread(threadId)).map { toDto(it, withContent = false) }

    private fun toDto(chatMessage: ChatMessage, withContent: Boolean): ChatMessageDTO {
        val dto = modelMapper.mapTo<ChatMessageDTO>(chatMessage)
        val path = chatMessage.chatAttachment
        if (!path.isNullOrEmpty()) {
            val file = fileStorageService.loadFileAsResource(path)
            dto.chatAttachment = ChatAttachmentDTO().apply {
                fileName = file.filename
                fileType = file.filename?.takeIf { '.' in it }?.substringAfter('.')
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
        modelMapper.mapTo(chatThreadRepository.findOneByPatientAndOffice(modelMapper.mapTo(patient), modelMapper.mapTo(office)))

    @Throws(IOException::class)
    override fun findChatMessageById(messageId: Long): ChatMessageDTO =
        toDto(chatMessageRepository.findById(messageId).orElseThrow { chatConflict(messageId) }, withContent = true)

    private fun store(attachment: ChatAttachmentDTO, chatThread: ChatThread): String? {
        val name = "${LocalDateTime.now().format(attachmentTimeFormat)}_${attachment.fileName}"
        val path = Paths.get(chatThread.office!!.id.toString(), chatThread.id.toString(), name).toString()
        return fileStorageService.storeFile(MockMultipartFile("file", path, "text/plain", attachment.fileContent))
    }

    override fun increaseUnreadMessagesByChatThreadID(threadId: Long) {
        val chatThread = findThread(threadId)
        chatThread.unreadMessages++
        chatThreadRepository.save(chatThread)
    }

    override fun setZeroUnreadMessagesByChatThreadID(threadId: Long) {
        val chatThread = findThread(threadId)
        chatThread.unreadMessages = 0
        chatThreadRepository.save(chatThread)
    }

    private fun findThread(threadId: Long): ChatThread = chatThreadRepository.findById(threadId)
        .orElseThrow { ResourceNotFoundException("Kein Chat mit der ID $threadId gefunden!") }

    private fun chatConflict(id: Long) =
        ResponseStatusException(HttpStatus.CONFLICT, "Kein Chat mit der ID $id gefunden!", ResourceNotFoundException())
}
