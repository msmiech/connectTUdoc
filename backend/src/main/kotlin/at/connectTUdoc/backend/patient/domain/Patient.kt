package at.connectTUdoc.backend.patient.domain

import at.connectTUdoc.backend.chat.domain.ChatThread
import at.connectTUdoc.backend.common.domain.Person
import com.fasterxml.jackson.annotation.JsonManagedReference
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.OneToMany
import java.util.Objects

@Entity(name = "patient")
class Patient : Person() {
    var svnr: String? = null

    @OneToMany(mappedBy = "patient", cascade = [CascadeType.ALL], orphanRemoval = true)
    @JsonManagedReference
    var chatThreads: MutableList<ChatThread>? = null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Patient
        return svnr == other.svnr &&
                chatThreads == other.chatThreads
    }

    override fun hashCode(): Int = Objects.hash(svnr, chatThreads)
}
