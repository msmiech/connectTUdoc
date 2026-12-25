package at.connectTUdoc.backend.medicine.application

import java.util.Objects

class MedicineDTO {
    var id: String? = null
    var name: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as MedicineDTO
        return id == other.id &&
                name == other.name
    }

    override fun hashCode(): Int = Objects.hash(id, name)
}
