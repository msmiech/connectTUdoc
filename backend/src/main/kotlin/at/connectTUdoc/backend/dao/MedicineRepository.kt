package at.connectTUdoc.backend.dao

import at.connectTUdoc.backend.model.Medicine
import org.springframework.data.jpa.repository.JpaRepository

interface MedicineRepository : JpaRepository<Medicine, String>
