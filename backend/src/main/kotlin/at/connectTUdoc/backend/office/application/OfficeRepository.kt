package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.MedicalWorker
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.domain.Patient
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface OfficeRepository : JpaRepository<Office, Long> {

    fun findOfficesByName(name: String): List<Office>

    fun findOfficesByNameIgnoreCaseContaining(name: String): List<Office>

    /** Offices where at least one of these people works. */
    fun findOfficesByOfficeWorkersIn(medicalWorkers: List<MedicalWorker>): List<Office>

    fun findOfficeByOfficeWorkersContaining(medicalWorker: MedicalWorker): Optional<Office>

    fun existsByOfficeWorkersUid(uid: String): Boolean

    /** Offices where the patient is registered. */
    fun findOfficesByOfficePatientsContaining(patient: Patient?): List<Office>
}
