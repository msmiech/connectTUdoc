package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.helper.currentUid
import at.connectTUdoc.backend.service.MedicalWorkerService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "The MedicalWorker REST service")
@RestController
@RequestMapping("/medicalworker")
@CrossOrigin
class MedicalWorkerController(private val medicalWorkerService: MedicalWorkerService) {

    @GetMapping("/fire")
    @Operation(summary = "Get medical worker id with the uid")
    fun getMedicalWorkerID(): MedicalWorkerDTO = medicalWorkerService.findMedicalWorkerByUID(currentUid())
}
