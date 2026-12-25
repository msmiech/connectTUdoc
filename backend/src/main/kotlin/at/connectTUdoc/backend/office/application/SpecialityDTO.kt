package at.connectTUdoc.backend.office.application

import java.util.Objects

class SpecialityDTO {
    var id: Long? = null
    var specialityName: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SpecialityDTO
        return id == other.id &&
                specialityName == other.specialityName
    }

    override fun hashCode(): Int = Objects.hash(id, specialityName)
}
