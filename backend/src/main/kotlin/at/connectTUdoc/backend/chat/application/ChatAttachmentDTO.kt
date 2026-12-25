package at.connectTUdoc.backend.chat.application

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.Objects

class ChatAttachmentDTO {
    @JsonIgnore
    var fileContent: ByteArray? = null
    var fileName: String? = null
    var fileType: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChatAttachmentDTO
        return fileName == other.fileName &&
                fileType == other.fileType
    }

    override fun hashCode(): Int = Objects.hash(fileName, fileType)

    fun hasNameAndContent(): Boolean = !fileName.isNullOrEmpty() && fileContent?.isNotEmpty() == true
}
