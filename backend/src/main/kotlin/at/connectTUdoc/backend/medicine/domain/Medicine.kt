package at.connectTUdoc.backend.medicine.domain

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.util.Objects

@Entity
class Medicine {
    @Id
    var id: String? = null
    var name: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Medicine
        return id == other.id &&
                name == other.name
    }

    override fun hashCode(): Int = Objects.hash(id, name)
}
