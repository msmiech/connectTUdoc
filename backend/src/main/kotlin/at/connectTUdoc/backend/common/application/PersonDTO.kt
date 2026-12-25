package at.connectTUdoc.backend.common.application

import java.util.Objects

abstract class PersonDTO {
    var id: Long? = null
    var uid: String? = null
    var preTitle: String? = null
    var firstName: String? = null
    var lastName: String? = null
    var posTitle: String? = null

    // Kotlin would name them getEMail and setEMail, and the JSON field would change
    @get:JvmName("geteMail")
    @set:JvmName("seteMail")
    var eMail: String? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as PersonDTO
        return id == other.id &&
                uid == other.uid &&
                preTitle == other.preTitle &&
                firstName == other.firstName &&
                lastName == other.lastName &&
                posTitle == other.posTitle &&
                eMail == other.eMail
    }

    override fun hashCode(): Int = Objects.hash(id, uid, preTitle, firstName, lastName, posTitle, eMail)
}
