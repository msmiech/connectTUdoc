package at.connectTUdoc.backend.office.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.util.Objects

@Entity
class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    var street: String? = null
    var number: String? = null
    var door: String? = null
    var floor: String? = null
    var place: String? = null
    var zip: Int = 0
    var city: String? = null
    var country: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Address
        return id == other.id &&
                street == other.street &&
                number == other.number &&
                door == other.door &&
                floor == other.floor &&
                place == other.place &&
                zip == other.zip &&
                city == other.city &&
                country == other.country
    }

    override fun hashCode(): Int = Objects.hash(id, street, number, door, floor, place, zip, city, country)
}
