package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.MedicalWorkerDTO

interface MedicalWorkerService {

    fun findMedicalWorkerById(id: Long): MedicalWorkerDTO

    fun findMedicalWorkerByUID(uid: String): MedicalWorkerDTO
}
