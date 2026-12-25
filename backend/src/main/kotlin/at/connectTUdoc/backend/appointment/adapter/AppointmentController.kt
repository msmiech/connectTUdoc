package at.connectTUdoc.backend.appointment.adapter

import at.connectTUdoc.backend.appointment.application.AppointmentDTO
import at.connectTUdoc.backend.appointment.application.AppointmentService
import at.connectTUdoc.backend.common.application.currentUid
import at.connectTUdoc.backend.common.application.currentUser
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "The Appointment REST service")
@RestController
@RequestMapping("/appointment")
@CrossOrigin
class AppointmentController(private val appointmentService: AppointmentService) {

    @GetMapping("/available/{officeId}/{date}")
    @Operation(summary = "Get a list of all available appointments for a given date and office")
    fun getAllAvailableAppointmentsByDateAndOffice(@PathVariable officeId: Long, @PathVariable date: String): List<AppointmentDTO> =
        appointmentService.getAvailableAppointmentsByOfficeAndDate(officeId, date)

    @GetMapping("/patient")
    @Operation(summary = "Get a list of all appointments of the the currently logged in user")
    fun getAllAppointmentsOfPatient(): List<AppointmentDTO> = appointmentService.getAllAppointmentsOfLoggedInUser()

    @PostMapping
    @Operation(summary = "Create a new appointment")
    fun postSignupForAppointment(@RequestBody appointment: AppointmentDTO): Boolean {
        appointmentService.createAppointment(appointment, currentUser())
        return true
    }

    @PutMapping
    @Operation(summary = "Update an appointment identified by its ID")
    fun updateAppointment(@RequestBody appointment: AppointmentDTO): AppointmentDTO = appointmentService.updateAppointment(appointment, currentUid())

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an appointment by its id")
    fun deleteAppointment(@PathVariable id: Long) = appointmentService.deleteAppointmentById(id, currentUid())

    @GetMapping("/office/{id}")
    @Operation(summary = "Get a list of appointments by office")
    fun getAppointmentsByOffice(@PathVariable("id") officeId: Long, @RequestParam start: String, @RequestParam end: String): List<AppointmentDTO> =
        appointmentService.getAppointmentBetweenDatesByOffice(officeId, start, end, currentUid())
}
