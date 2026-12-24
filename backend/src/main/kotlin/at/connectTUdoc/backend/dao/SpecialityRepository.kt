package at.connectTUdoc.backend.dao

import at.connectTUdoc.backend.model.Speciality
import org.springframework.data.jpa.repository.JpaRepository

interface SpecialityRepository : JpaRepository<Speciality, Long> {

    fun findFirstBySpecialityName(specialityName: String): Speciality?

    fun findSpecialitiesBySpecialityNameIgnoreCaseContaining(name: String): List<Speciality>
}
