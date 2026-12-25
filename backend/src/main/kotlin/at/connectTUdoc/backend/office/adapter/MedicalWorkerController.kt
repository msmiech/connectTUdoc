package at.connectTUdoc.backend.office.adapter

import at.connectTUdoc.backend.common.application.currentUid
import at.connectTUdoc.backend.office.application.MedicalWorkerDTO
import at.connectTUdoc.backend.office.application.MedicalWorkerService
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
