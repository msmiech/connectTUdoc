package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.MedicalWorker
import at.connectTUdoc.backend.office.domain.Speciality
import org.springframework.data.jpa.repository.JpaRepository

interface MedicalWorkerRepository : JpaRepository<MedicalWorker, Long> {

    fun findMedicalWorkerByFirstNameIgnoreCaseContainingOrLastNameIgnoreCaseContaining(firstName: String, lastName: String): List<MedicalWorker>

    fun findMedicalWorkerBySpecialitiesIn(specialities: List<Speciality>): List<MedicalWorker>

    fun findMedicalWorkerByUidEquals(uid: String): MedicalWorker?
}
