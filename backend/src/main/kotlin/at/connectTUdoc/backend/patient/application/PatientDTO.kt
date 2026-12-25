package at.connectTUdoc.backend.patient.application

import at.connectTUdoc.backend.common.application.PersonDTO
import java.util.Objects

class PatientDTO : PersonDTO() {
    var svnr: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        if (!super.equals(other)) return false
        other as PatientDTO
        return svnr == other.svnr
    }

    override fun hashCode(): Int = Objects.hash(super.hashCode(), svnr)
}
