package at.connectTUdoc.backend.appointment.application

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import at.connectTUdoc.backend.office.application.OfficeDTO
import at.connectTUdoc.backend.patient.application.PatientDTO
import com.fasterxml.jackson.annotation.JsonFormat
import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer
import java.time.LocalDateTime

class AppointmentDTO {
    var id: Long? = null
    var office: OfficeDTO? = null
    var patient: PatientDTO? = null
    @JsonDeserialize(using = LocalDateTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALDATETIME)
    var appointmentBegin: LocalDateTime? = null
    @JsonDeserialize(using = LocalDateTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALDATETIME)
    var appointmentEnd: LocalDateTime? = null
    var patientName: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as AppointmentDTO
        return id == other.id &&
                patientName == other.patientName &&
                appointmentBegin == other.appointmentBegin &&
                appointmentEnd == other.appointmentEnd &&
                (office == null) == (other.office == null) && office?.id == other.office?.id &&
                (patient == null) == (other.patient == null) && patient?.id == other.patient?.id
    }

    override fun hashCode(): Int {
        val values = mutableListOf<Any?>(id, appointmentBegin, appointmentEnd)
        office?.let { values += it.id }
        patient?.let { values += it.id }
        return values.hashCode()
    }
}
