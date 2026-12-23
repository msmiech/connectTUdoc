package at.connectTUdoc.backend.controller;

import at.connectTUdoc.backend.dto.MedicalWorkerDTO;
import at.connectTUdoc.backend.service.MedicalWorkerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * This class handles the methods to communicate with the backend and the medical worker
 */
@Tag(name = "The MedicalWorker REST service")
@RestController
@RequestMapping("/medicalworker")
public class MedicalWorkerController {

    private static final Logger LOG = LoggerFactory.getLogger(MedicalWorkerController.class);

    @Autowired
    MedicalWorkerService medicalWorkerService;
    @Autowired
    ModelMapper modelMapper;

    @GetMapping("/fire")
    @Operation(summary = "Get medical worker id with the uid")
    @CrossOrigin
    @ResponseBody
    public MedicalWorkerDTO getMedicalWorkerID() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String uid = authentication.getName();
        return medicalWorkerService.findMedicalWorkerByUID(uid);
    }
}
