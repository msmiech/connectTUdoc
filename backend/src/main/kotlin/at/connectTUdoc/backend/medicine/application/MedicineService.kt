package at.connectTUdoc.backend.medicine.application

interface MedicineService {

    fun getMedicineById(id: String): MedicineDTO
}
