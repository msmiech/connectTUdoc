package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.MedicalWorkerDTO

interface MedicalWorkerService {

    fun findMedicalWorkerById(id: Long): MedicalWorkerDTO

    fun createMedicalWorker(medicalWorker: MedicalWorkerDTO): MedicalWorkerDTO

    fun deleteMedicalWorker(id: Long)

    fun updateMedicalWorker(medicalWorker: MedicalWorkerDTO): MedicalWorkerDTO

    fun findAllMedicalWorkers(): List<MedicalWorkerDTO>

    fun findMedicalWorkerByUID(uid: String): MedicalWorkerDTO
}
