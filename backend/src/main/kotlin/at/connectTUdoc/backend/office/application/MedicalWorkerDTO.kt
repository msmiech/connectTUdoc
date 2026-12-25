package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.common.application.PersonDTO
import at.connectTUdoc.backend.office.domain.MedWorkerType
import java.util.Objects

class MedicalWorkerDTO : PersonDTO() {
    var specialities: MutableList<SpecialityDTO>? = null
    var type: MedWorkerType? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        if (!super.equals(other)) return false
        other as MedicalWorkerDTO
        return specialities == other.specialities &&
                type == other.type
    }

    override fun hashCode(): Int = Objects.hash(super.hashCode(), specialities, type)
}
