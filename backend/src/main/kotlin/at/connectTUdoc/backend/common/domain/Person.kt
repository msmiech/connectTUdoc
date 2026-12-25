package at.connectTUdoc.backend.common.domain

import jakarta.persistence.Column
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import java.util.Objects

@MappedSuperclass
abstract class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    @Column(unique = true)
    var uid: String? = null
    var preTitle: String? = null
    var firstName: String? = null
    var lastName: String? = null
    var posTitle: String? = null
    private var eMail: String? = null

    // Written out, because Kotlin would name them getEMail and setEMail, and the JSON field would change
    fun geteMail(): String? = eMail

    fun seteMail(eMail: String?) {
        this.eMail = eMail
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Person
        return id == other.id &&
                uid == other.uid &&
                preTitle == other.preTitle &&
                firstName == other.firstName &&
                lastName == other.lastName &&
                posTitle == other.posTitle &&
                geteMail() == other.geteMail()
    }

    override fun hashCode(): Int = Objects.hash(id, uid, preTitle, firstName, lastName, posTitle, geteMail())
}
