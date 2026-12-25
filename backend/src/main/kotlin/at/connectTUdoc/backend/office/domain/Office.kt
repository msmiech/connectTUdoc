package at.connectTUdoc.backend.office.domain

import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.patient.domain.Patient
import com.fasterxml.jackson.annotation.JsonManagedReference
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import java.util.Objects

@Entity
class Office {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    var name: String? = null
    var phone: String? = null
    var fax: String? = null
    @OneToOne(cascade = [CascadeType.ALL])
    var address: Address? = null
    var email: String? = null

    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id")
    @JsonManagedReference
    private var officehours: MutableList<OfficeHour>? = null

    @OneToMany(cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id")
    @JsonManagedReference
    var appointments: MutableList<Appointment>? = null

    // Staff and patients stay when the office is deleted
    @ManyToMany(cascade = [CascadeType.PERSIST, CascadeType.MERGE])
    @JoinTable(
        name = "OfficeWorker",
        joinColumns = [JoinColumn(name = "officeID", referencedColumnName = "id")],
        inverseJoinColumns = [JoinColumn(name = "medicalWorkerID", referencedColumnName = "id")]
    )
    @JsonManagedReference
    var officeWorkers: MutableList<MedicalWorker>? = null

    @ManyToMany(cascade = [CascadeType.PERSIST, CascadeType.MERGE])
    @JoinTable(
        name = "OfficePatient",
        joinColumns = [JoinColumn(name = "officeID", referencedColumnName = "id")],
        inverseJoinColumns = [JoinColumn(name = "patientID", referencedColumnName = "id")]
    )
    @JsonManagedReference
    var officePatients: MutableList<Patient>? = null

    // The two names differ since 2019 (hours, Hours). ModelMapper finds the values by these names.
    fun getOfficehours(): MutableList<OfficeHour>? = officehours

    fun setOfficeHours(officehours: MutableList<OfficeHour>?) {
        this.officehours = officehours
    }

    fun hasStaff(uid: String): Boolean = officeWorkers.orEmpty().any { it.uid == uid }

    fun hasDoctor(uid: String): Boolean = officeWorkers.orEmpty().any { it.uid == uid && it.type == MedWorkerType.DOCTOR }

    fun addOfficePatient(patient: Patient) {
        val patients = officePatients ?: ArrayList<Patient>().also { officePatients = it }
        patients.add(patient)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Office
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

    override fun hashCode(): Int = Objects.hash(id, name, phone, fax, address, email, officehours, appointments, officeWorkers, officePatients)
}
