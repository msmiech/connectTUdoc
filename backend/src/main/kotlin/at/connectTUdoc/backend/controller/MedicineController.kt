package at.connectTUdoc.backend.controller;

import at.connectTUdoc.backend.dto.MedicineDTO;
import at.connectTUdoc.backend.service.MedicineService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * This class handles the methods to communicate with the backend and the medicine
 */
@Tag(name = "The Medicine REST service")
@RestController
@RequestMapping("/medicine")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/{id}")
    @Operation(summary = "Get the medicine for the given id")
    @CrossOrigin
    public MedicineDTO findMedicineById(@PathVariable("id") String id) {
        return medicineService.getMedicineById(id);
    }
}
