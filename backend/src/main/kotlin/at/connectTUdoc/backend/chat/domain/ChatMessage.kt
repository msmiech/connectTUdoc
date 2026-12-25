package at.connectTUdoc.backend.chat.domain

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer
import java.time.LocalDateTime
import java.util.Objects

@Entity
class ChatMessage() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    var patientMessage: Boolean? = null
    var senderUid: String? = null
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chatThreadId")
    var chatThread: ChatThread? = null
    @JsonDeserialize(using = LocalDateTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALDATETIME)
    var createDateTime: LocalDateTime? = null
    @Column(columnDefinition = "TEXT")
    var message: String? = null
    var chatAttachmentPresent: Boolean? = null
    /** Path in the upload folder. */
    var chatAttachment: String? = null

    /** Name that the sender gave the file. Never part of a path. */
    @Column(columnDefinition = "TEXT")
    var attachmentName: String? = null

    constructor(
        patientMessage: Boolean?,
        senderUid: String?,
        chatThread: ChatThread?,
        createDateTime: LocalDateTime?,
        message: String?,
        chatAttachment: String?,
        chatAttachmentPresent: Boolean?
    ) : this() {
        this.patientMessage = patientMessage
        this.senderUid = senderUid
        this.chatThread = chatThread
        this.createDateTime = createDateTime
        this.message = message
        this.chatAttachment = chatAttachment
        this.chatAttachmentPresent = chatAttachmentPresent
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChatMessage
        return id == other.id &&
                patientMessage == other.patientMessage &&
                senderUid == other.senderUid &&
                chatThread == other.chatThread &&
                createDateTime == other.createDateTime &&
                message == other.message &&
                chatAttachmentPresent == other.chatAttachmentPresent
    }

    override fun hashCode(): Int = Objects.hash(id, patientMessage, senderUid, chatThread, createDateTime, message, chatAttachment, chatAttachmentPresent)
}
