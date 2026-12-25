package at.connectTUdoc.backend.office.domain

import at.connectTUdoc.backend.common.domain.Person
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import java.util.Objects

@Entity(name = "medicalworker")
class MedicalWorker : Person() {
    @ManyToMany(cascade = [CascadeType.ALL])
    @JoinTable(
        name = "DoctorSpeciality",
        joinColumns = [JoinColumn(name = "doctorID", referencedColumnName = "id")],
        inverseJoinColumns = [JoinColumn(name = "specialityID", referencedColumnName = "id")]
    )
    var specialities: MutableList<Speciality>? = null
    var type: MedWorkerType? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        if (!super.equals(other)) return false
        other as MedicalWorker
        return specialities == other.specialities &&
                type == other.type
    }

    override fun hashCode(): Int = Objects.hash(super.hashCode(), specialities, type)

    override fun toString(): String = "MedicalWorker{specialities=$specialities, type=$type}"
}
