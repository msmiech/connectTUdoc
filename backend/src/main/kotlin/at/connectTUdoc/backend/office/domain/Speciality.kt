package at.connectTUdoc.backend.office.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.util.Objects

@Entity
class Speciality {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    var specialityName: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Speciality
        return id == other.id &&
                specialityName == other.specialityName
    }

    override fun hashCode(): Int = Objects.hash(id, specialityName)
}
