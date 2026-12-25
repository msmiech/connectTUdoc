package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.RegistrationCode
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock

interface RegistrationCodeRepository : JpaRepository<RegistrationCode, Long> {

    /** Parallel requests wait here for each other. Otherwise they could try more codes than allowed. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findByPatientId(patientId: Long): RegistrationCode?
}
