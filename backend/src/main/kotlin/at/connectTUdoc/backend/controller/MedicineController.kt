package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.dto.MedicineDTO
import at.connectTUdoc.backend.service.MedicineService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "The Medicine REST service")
@RestController
@RequestMapping("/medicine")
@CrossOrigin
class MedicineController(private val medicineService: MedicineService) {

    @GetMapping("/{id}")
    @Operation(summary = "Get the medicine for the given id")
    fun findMedicineById(@PathVariable id: String): MedicineDTO = medicineService.getMedicineById(id)
}
