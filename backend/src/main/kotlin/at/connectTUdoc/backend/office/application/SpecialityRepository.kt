package at.connectTUdoc.backend.office.application

import at.connectTUdoc.backend.office.domain.Speciality
import org.springframework.data.jpa.repository.JpaRepository

interface SpecialityRepository : JpaRepository<Speciality, Long> {

    fun findFirstBySpecialityName(specialityName: String): Speciality?

    fun findSpecialitiesBySpecialityNameIgnoreCaseContaining(name: String): List<Speciality>
}
