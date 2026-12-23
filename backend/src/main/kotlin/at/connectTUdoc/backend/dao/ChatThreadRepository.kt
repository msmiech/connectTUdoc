package at.connectTUdoc.backend.dao

import at.connectTUdoc.backend.model.ChatThread
import at.connectTUdoc.backend.model.Office
import at.connectTUdoc.backend.model.Patient
import org.springframework.data.jpa.repository.JpaRepository

interface ChatThreadRepository : JpaRepository<ChatThread, Long> {

    fun findAllByOffice(office: Office): List<ChatThread>

    fun findAllByPatient(patient: Patient): List<ChatThread>

    fun findOneByPatientAndOffice(patient: Patient, office: Office): ChatThread?
}
