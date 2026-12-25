package at.connectTUdoc.backend.chat.application

import at.connectTUdoc.backend.chat.domain.ChatThread
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.domain.Patient
import org.springframework.data.jpa.repository.JpaRepository

interface ChatThreadRepository : JpaRepository<ChatThread, Long> {

    fun findAllByOffice(office: Office): List<ChatThread>

    fun findAllByPatient(patient: Patient): List<ChatThread>

    /** Older data can contain several. The first one has the oldest messages. */
    fun findFirstByPatientAndOfficeOrderById(patient: Patient, office: Office): ChatThread?

    fun existsByOffice(office: Office): Boolean
}
