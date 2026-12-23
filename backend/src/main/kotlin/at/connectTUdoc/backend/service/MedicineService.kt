package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.MedicineDTO

interface MedicineService {

    fun getMedicineById(id: String): MedicineDTO
}
