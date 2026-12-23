package at.connectTUdoc.backend.dao

import at.connectTUdoc.backend.model.MedicalWorker
import at.connectTUdoc.backend.model.Speciality
import org.springframework.data.jpa.repository.JpaRepository

interface MedicalWorkerRepository : JpaRepository<MedicalWorker, Long> {

    fun findMedicalWorkerByFirstNameIgnoreCaseContainingOrLastNameIgnoreCaseContaining(firstName: String, lastName: String): List<MedicalWorker>

    fun findMedicalWorkerBySpecialitiesIn(specialities: List<Speciality>): List<MedicalWorker>

    fun findMedicalWorkerByUidEquals(uid: String): MedicalWorker?
}
