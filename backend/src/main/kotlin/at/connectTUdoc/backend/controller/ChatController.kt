package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.dto.ChatAttachmentDTO
import at.connectTUdoc.backend.dto.ChatMessageDTO
import at.connectTUdoc.backend.dto.ChatThreadDTO
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.helper.currentUid
import at.connectTUdoc.backend.service.ChatService
import at.connectTUdoc.backend.service.FirebaseService
import at.connectTUdoc.backend.service.MedicalWorkerService
import at.connectTUdoc.backend.service.OfficeService
import at.connectTUdoc.backend.service.PatientService
import com.google.firebase.FirebaseException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import java.io.IOException
import org.slf4j.LoggerFactory
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.server.ResponseStatusException

@Tag(name = "The Chat REST service")
@RestController
@RequestMapping("/chat")
@CrossOrigin
class ChatController(
    private val chatService: ChatService,
    private val medicalWorkerService: MedicalWorkerService,
    private val patientService: PatientService,
    private val officeService: OfficeService,
    private val firebaseService: FirebaseService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @GetMapping("/thread")
    @Operation(summary = "Get a list of all chat threads between the office and patients")
    fun findAllChatThreads(): List<ChatThreadDTO> {
        val uid = currentUid()
        return if (patientService.existsByUid(uid)) {
            chatService.findAllChatThreads(patientService.findPatientByUid(uid))
        } else {
            chatService.findAllChatThreads(officeOfStaff(uid))
        }
    }

    @GetMapping("/thread/{threadID}")
    @Operation(summary = "Get a chat thread by its id")
    fun getThreadByThreadID(@PathVariable threadID: Long): ChatThreadDTO = chatService.getChatThreadByThreadID(threadID)

    @GetMapping("/officeThread/{officeID}")
    @Operation(summary = "Get the chat thread of the current user with a specific office")
    fun getPatientsThreadByOfficeID(@PathVariable officeID: Long): ChatThreadDTO =
        chatService.findChatThread(patientService.findPatientByUid(currentUid()), officeService.findOfficeById(officeID))

    /** @param id the office if a patient asks, the patient if the staff asks */
    @PostMapping("/thread")
    @Operation(summary = "Create new thread")
    fun createThread(@RequestBody id: Long): ChatThreadDTO {
        val uid = currentUid()
        if (patientService.existsByUid(uid)) {
            return chatService.createThread(patientService.findPatientByUid(uid), officeService.findOfficeById(id))
        }
        val office = officeOfStaff(uid) // first, so that strangers cannot find out which patients exist
        val patient = patientService.findPatientById(id) ?: throw ResourceNotFoundException("Kein Patient mit der ID: $id gespeichert.")
        return chatService.createThread(patient, office)
    }

    @GetMapping("/message/{threadID}")
    @Operation(summary = "Get a list of all chat messages of a specific chat thread")
    fun getAllChatMessagesByThreadID(@PathVariable threadID: Long): List<ChatMessageDTO> {
        if (!patientService.existsByUid(currentUid())) {
            chatService.setZeroUnreadMessagesByChatThreadID(threadID)
        }
        return chatService.findAllChatMessagesByThreadID(threadID)
    }

    @PostMapping("/message/{threadID}")
    @Operation(summary = "Post a simple message without attachment")
    fun createSimpleMessage(@RequestBody message: String, @PathVariable threadID: Long): ChatMessageDTO =
        createMessage(message, threadID, null)

    @PostMapping("/attachment/{threadID}")
    @Operation(summary = "Post a a chat message with file attachment")
    fun createMessageWithAttachment(@PathVariable threadID: Long, @RequestParam message: String, @RequestParam file: MultipartFile): ChatMessageDTO {
        val attachment = try {
            ChatAttachmentDTO().apply {
                fileContent = file.bytes
                fileName = file.originalFilename
                fileType = file.contentType
            }
        } catch (e: IOException) {
            log.error("Could not read file attachment of message: {}", e.message)
            null
        }
        return createMessage(message, threadID, attachment)
    }

    private fun createMessage(message: String, threadID: Long, attachment: ChatAttachmentDTO?): ChatMessageDTO {
        val uid = currentUid()
        val chatThread = chatService.getChatThreadByThreadID(threadID)
        chatService.increaseUnreadMessagesByChatThreadID(threadID)

        val fromPatient = patientService.existsByUid(uid)
        val participants = if (fromPatient) listOf(chatThread.patient!!) else chatThread.office!!.officeWorkers!!
        if (participants.none { it.uid == uid }) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Der Benutzer ist kein Teilnehmer an diesem Chat!", ResourceNotFoundException())
        }

        val newMessage = chatService.createMessage(message, threadID, fromPatient, uid, attachment)
        try {
            sendNotifications(chatThread, fromPatient)
        } catch (e: FirebaseException) {
            log.error("Can't send notification!")
        }
        return newMessage
    }

    /** Without title and body, the devices of the sender only fetch the new message. The other side sees a notification. */
    private fun sendNotifications(chatThread: ChatThreadDTO, fromPatient: Boolean) {
        val patient = chatThread.patient!!
        val office = chatThread.office!!
        val patientTopic = patient.uid!!
        val officeTopic = "office-${office.id}"
        if (fromPatient) {
            firebaseService.sendNotification("", "", office.id.toString(), patientTopic)
            firebaseService.sendNotification("${patient.firstName} ${patient.lastName}", "Neue Nachricht", chatThread.id.toString(), officeTopic)
        } else {
            firebaseService.sendNotification("", "", chatThread.id.toString(), officeTopic)
            firebaseService.sendNotification(office.name!!, "Neue Nachricht", office.id.toString(), patientTopic)
        }
    }

    @GetMapping("/attachment/{messageid}")
    @Operation(summary = "Get the attachment of a specific message")
    fun getAttachmentToMessage(@PathVariable messageid: Long): ResponseEntity<ByteArray> {
        val attachment = chatService.findChatMessageById(messageid).chatAttachment!!
        val disposition = ContentDisposition.attachment().filename(attachment.fileName!!, Charsets.UTF_8).build()
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
            .body(attachment.fileContent)
    }

    private fun officeOfStaff(uid: String) = officeService.findOfficeByMedicalWorker(medicalWorkerService.findMedicalWorkerByUID(uid))
}
