package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.appointment.application.AppointmentDTO
import at.connectTUdoc.backend.patient.application.PatientDTO
import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.Objects

class OfficeDTO {
    var id: Long? = null
    var name: String? = null
    var phone: String? = null
    var fax: String? = null
    var address: AddressDTO? = null
    var email: String? = null
    private var officehours: MutableList<OfficeHourDTO>? = null

    @JsonIgnore
    var appointments: MutableList<AppointmentDTO>? = null
        set(value) {
            field = value ?: ArrayList()
        }
    var officeWorkers: MutableList<MedicalWorkerDTO>? = null
        set(value) {
            field = value ?: ArrayList()
        }
    @JsonIgnore
    var officePatients: MutableList<PatientDTO>? = null

    /** Sorted by weekday. */
    fun getOfficehours(): MutableList<OfficeHourDTO>? {
        officehours?.sortBy { it.daytype }
        return officehours
    }

    fun setOfficehours(officehours: MutableList<OfficeHourDTO>?) {
        this.officehours = officehours ?: ArrayList()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OfficeDTO
        return id == other.id &&
                name == other.name &&
                phone == other.phone &&
                fax == other.fax &&
                address == other.address &&
                email == other.email &&
                officehours == other.officehours &&
                officeWorkers == other.officeWorkers &&
                officePatients == other.officePatients &&
                (appointments.isNullOrEmpty() && other.appointments.isNullOrEmpty() || appointments == other.appointments)
    }

    override fun hashCode(): Int = Objects.hash(id, name, phone, fax, address, email, officehours, officeWorkers, officePatients)
}
