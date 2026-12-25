package at.connectTUdoc.backend.medicine.application

import at.connectTUdoc.backend.medicine.domain.Medicine
import org.springframework.data.jpa.repository.JpaRepository

interface MedicineRepository : JpaRepository<Medicine, String>
