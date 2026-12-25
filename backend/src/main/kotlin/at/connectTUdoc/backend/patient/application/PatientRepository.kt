package at.connectTUdoc.backend.patient.application

import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.domain.Patient
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface PatientRepository : JpaRepository<Patient, Long> {

    fun findPatientByUid(uid: String): Patient?

    fun deletePatientByUid(uid: String)

    fun existsByUid(uid: String): Boolean

    /** Patients who have an appointment at the office but are not registered there. */
    @Query(
        """
        Select p from at.connectTUdoc.backend.patient.domain.Patient p
        where exists (Select a from Appointment a where a.office = :office AND a.patient = p)
        AND EXISTS (Select o from Office o where o = :office AND p not member of o.officePatients)
        ORDER BY p.lastName, p.firstName"""
    )
    fun getUnconfirmedPatients(office: Office): List<Patient>
}
