package at.connectTUdoc.backend.chat.domain

import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.domain.Patient
import com.fasterxml.jackson.annotation.JsonBackReference
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import java.util.Objects

@Entity
class ChatThread() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    @JsonBackReference
    var patient: Patient? = null
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id")
    @JsonBackReference
    var office: Office? = null
    @Column(name = "unreadMessages", columnDefinition = "int default 0")
    var unreadMessages: Int = 0

    constructor(patient: Patient?, office: Office?) : this() {
        this.patient = patient
        this.office = office
    }

    /** SEC-04: the side this user is on, or null if the chat is none of their business. */
    fun roleOf(uid: String): ChatRole? = when {
        patient?.uid == uid -> ChatRole.PATIENT
        office?.hasStaff(uid) == true -> ChatRole.OFFICE
        else -> null
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChatThread
        return id == other.id &&
                patient?.id == other.patient?.id &&
                office?.id == other.office?.id
    }

    override fun hashCode(): Int = Objects.hash(id, patient, office)

    override fun toString(): String = "ChatThread{id=$id, Patient=${patient?.id}, Office=${office?.id}}"
}
