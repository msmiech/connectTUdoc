package at.connectTUdoc.backend.chat.application

import at.connectTUdoc.backend.office.application.OfficeDTO
import at.connectTUdoc.backend.patient.application.PatientDTO
import java.util.Objects

class ChatThreadDTO {
    var id: Long? = null
    var patient: PatientDTO? = null
    var office: OfficeDTO? = null
    var unreadMessages: Int = 0

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChatThreadDTO
        return id == other.id &&
                patient?.id == other.patient?.id &&
                office?.id == other.office?.id
    }

    override fun hashCode(): Int = Objects.hash(id, patient?.id, office?.id)
}
