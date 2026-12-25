package at.connectTUdoc.backend.chat.application

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import com.fasterxml.jackson.annotation.JsonFormat
import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer
import java.time.LocalDateTime
import java.util.Objects

class ChatMessageDTO {
    var id: Long? = null
    @get:JvmName("isPatientMessage")
    var patientMessage: Boolean = false
    var senderUid: String? = null
    var chatThread: ChatThreadDTO? = null
    @JsonDeserialize(using = LocalDateTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALDATETIME)
    var createDateTime: LocalDateTime? = null
    var message: String? = null
    var chatAttachment: ChatAttachmentDTO? = null
    @get:JvmName("isChatAttachmentPresent")
    var chatAttachmentPresent: Boolean = false

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChatMessageDTO
        return id == other.id &&
                message == other.message &&
                chatThread?.id == other.chatThread?.id
    }

    override fun hashCode(): Int = Objects.hash(id, message, chatThread?.id)
}
