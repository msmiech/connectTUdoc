package at.connectTUdoc.backend.office.application

interface MedicalWorkerService {

    fun findMedicalWorkerById(id: Long): MedicalWorkerDTO

    fun findMedicalWorkerByUID(uid: String): MedicalWorkerDTO
}
