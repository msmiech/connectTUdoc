package at.connectTUdoc.backend.office.application

import java.util.Objects

class AddressDTO {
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
        other as AddressDTO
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
