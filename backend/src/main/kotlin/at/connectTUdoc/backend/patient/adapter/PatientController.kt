package at.connectTUdoc.backend.patient.adapter

import at.connectTUdoc.backend.common.adapter.currentUid
import at.connectTUdoc.backend.common.adapter.currentUser
import at.connectTUdoc.backend.common.application.NotificationService
import at.connectTUdoc.backend.patient.application.PatientDTO
import at.connectTUdoc.backend.patient.application.PatientService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "The Patient REST service")
@RestController
@RequestMapping("/patient")
@CrossOrigin
class PatientController(
    private val patientService: PatientService,
    private val notificationService: NotificationService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /** Also creates the patient on the first visit. */
    @GetMapping("/current")
    @Operation(summary = "Retrieve currently authenticated patient, if available")
    fun current(): PatientDTO {
        val user = currentUser()
        log.info("User with uid: {} is authenticated!", user.uid)
        return patientService.retrieveCurrentPatient(user)
    }

    /** @param registrationToken identifies the device that wants to receive notifications */
    @PostMapping("/subscribe")
    @Operation(summary = "Subscribes to notifications")
    fun subscribe(@RequestBody registrationToken: String): Boolean {
        notificationService.subscribeToTopic(registrationToken, currentUid())
        return true
    }
}
