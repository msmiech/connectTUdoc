package at.connectTUdoc.backend.appointment.domain

import at.connectTUdoc.backend.common.domain.MedConnectConstants
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.domain.Patient
import com.fasterxml.jackson.annotation.JsonBackReference
import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import tools.jackson.databind.annotation.JsonDeserialize
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer
import java.time.LocalDateTime

@Entity
class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    @ManyToOne
    @JsonBackReference
    var office: Office? = null
    @ManyToOne(fetch = FetchType.LAZY)
    var patient: Patient? = null
    @JsonDeserialize(using = LocalDateTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALDATETIME)
    var appointmentBegin: LocalDateTime? = null
    @JsonDeserialize(using = LocalDateTimeDeserializer::class)
    @JsonFormat(pattern = MedConnectConstants.JSON_FORMAT_LOCALDATETIME)
    var appointmentEnd: LocalDateTime? = null
    var patientName: String? = null

    fun timeSlot() = TimeSlot(appointmentBegin!!, appointmentEnd!!)

    /** SEC-04: the patient and the staff of the office, nobody else. */
    fun isOpenTo(uid: String): Boolean = patient?.uid == uid || office?.hasStaff(uid) == true

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Appointment
        return id == other.id &&
                patientName == other.patientName &&
                appointmentBegin == other.appointmentBegin &&
                appointmentEnd == other.appointmentEnd &&
                (office == null) == (other.office == null) && office?.id == other.office?.id &&
                (patient == null) == (other.patient == null) && patient?.id == other.patient?.id
    }

    override fun hashCode(): Int {
        val values = mutableListOf<Any?>(id, patientName, appointmentBegin, appointmentEnd)
        office?.let { values += it.id }
        patient?.let { values += it.id }
        return values.hashCode()
    }
}
