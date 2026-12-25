package at.connectTUdoc.backend.office.adapter

import at.connectTUdoc.backend.common.adapter.currentUid
import at.connectTUdoc.backend.common.application.NotificationService
import at.connectTUdoc.backend.office.application.MedicalWorkerService
import at.connectTUdoc.backend.office.application.OfficeDTO
import at.connectTUdoc.backend.office.application.OfficeService
import at.connectTUdoc.backend.office.application.RegistrationCodeDTO
import at.connectTUdoc.backend.patient.application.PatientDTO
import at.connectTUdoc.backend.patient.application.PatientService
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
import org.springframework.web.bind.annotation.RestController

@Tag(name = "The Office REST service")
@RestController
@RequestMapping("/office")
@CrossOrigin
class OfficeController(
    private val officeService: OfficeService,
    private val medicalWorkerService: MedicalWorkerService,
    private val patientService: PatientService,
    private val notificationService: NotificationService
) {

    @GetMapping
    @Operation(summary = "Get a list of all offices")
    fun findAllOffices(): List<OfficeDTO> = officeService.findAllOffices()

    @GetMapping("/{id}")
    @Operation(summary = "Get an office by its id")
    fun findOfficeById(@PathVariable id: Long): OfficeDTO = officeService.findOfficeById(id)

    @PostMapping
    @Operation(summary = "Register a new office")
    fun createOffice(@RequestBody officeDTO: OfficeDTO): OfficeDTO = officeService.createOffice(officeDTO, currentUid())

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an office by its id")
    fun deleteOfficeById(@PathVariable id: Long) = officeService.deleteOfficeById(id, currentUid())

    @PutMapping
    @Operation(summary = "Update an office identified by its ID")
    fun updateOffice(@RequestBody officeDTO: OfficeDTO): OfficeDTO = officeService.updateOffice(officeDTO, currentUid())

    @GetMapping("/searchText/{searchText}")
    @Operation(summary = "Find an office by his name, doctors name or name of the speciality")
    fun getOfficeBySearchText(@PathVariable searchText: String): List<OfficeDTO> =
        officeService.findOfficesByName(searchText) +
                officeService.getOfficeBySearchTextDoctorNameOnly(searchText) +
                officeService.getOfficeBySearchTextSpecialityNameOnly(searchText)

    @GetMapping("/searchTextNameOnly/{searchText}")
    @Operation(summary = "Find an office by his name only")
    fun getOfficeBySearchTextOfficeNameOnly(@PathVariable searchText: String): List<OfficeDTO> =
        officeService.getOfficeBySearchTextOfficeNameOnly(searchText)

    @GetMapping("/searchTextSpecialityNameOnly/{searchText}")
    @Operation(summary = "Find an office by workers speciality only")
    fun getOfficeBySearchTextSpecialityNameOnly(@PathVariable searchText: String): List<OfficeDTO> =
        officeService.getOfficeBySearchTextSpecialityNameOnly(searchText)

    @GetMapping("/searchTextDoctorNameOnly/{searchText}")
    @Operation(summary = "Find an office by doctors name only")
    fun getOfficeBySearchTextDoctorNameOnly(@PathVariable searchText: String): List<OfficeDTO> =
        officeService.getOfficeBySearchTextDoctorNameOnly(searchText)

    @GetMapping("/searchOfficeByMedicalWorker/{medicalWorkerID}")
    @Operation(summary = "Get an office by assigned medical worker")
    fun getOfficeByMedicalWorker(@PathVariable medicalWorkerID: Int): OfficeDTO =
        officeService.findOfficeByMedicalWorker(medicalWorkerService.findMedicalWorkerById(medicalWorkerID.toLong()))

    @GetMapping("/searchOfficeByLoggedInMedicalUser")
    @Operation(summary = "Get an office by assigned medical worker who is currently logged in")
    fun getOfficeByMedicalWorkerLoggedIn(): OfficeDTO =
        officeService.findOfficeByMedicalWorker(medicalWorkerService.findMedicalWorkerByUID(currentUid()))

    @GetMapping("/patientOffices")
    @Operation(summary = "Get all offices by patient")
    fun getOfficesByPatient(): List<OfficeDTO> = officeService.getOfficesByPatient(patientService.findPatientByUid(currentUid()))

    @GetMapping("/officePatients")
    @Operation(summary = "Get all patients by office")
    fun getPatientsToLoggedInUser(): List<PatientDTO> = officeService.getPatientsByOfficeId(getOfficeByMedicalWorkerLoggedIn().id!!)

    /** @param registrationToken identifies the device that wants to receive the notifications of the office */
    @PostMapping("/subscribe")
    @Operation(summary = "Subscribes to notifications")
    fun subscribe(@RequestBody registrationToken: String): Boolean {
        notificationService.subscribeToTopic(registrationToken, "office-${getOfficeByMedicalWorkerLoggedIn().id}")
        return true
    }

    @GetMapping("/{id}/patients/unconfirmed")
    @Operation(summary = "Get all unconfirmed patients by office")
    fun getUnconfirmedPatients(@PathVariable id: Long): List<PatientDTO> = officeService.getUnconfirmedPatients(id, currentUid())

    @DeleteMapping("/{officeid}/patient/{patientid}")
    @Operation(summary = "Declines a patient for the office")
    fun deleteAppointmentsByOfficeANDPatient(@PathVariable officeid: Long, @PathVariable patientid: Long) =
        officeService.deleteAppointmentsByOfficeANDPatient(officeid, patientid, currentUid())

    @PutMapping("/{officeid}/patient/{patientid}")
    @Operation(summary = "Adds a patient to an office")
    fun addOffice(@PathVariable officeid: Long, @PathVariable patientid: Long, @RequestBody code: RegistrationCodeDTO) =
        officeService.addPatientToOffice(officeid, patientid, code, currentUid())

    @GetMapping("/patient/registrationcode")
    @Operation(summary = "Returns a new code to register for an office")
    fun getRegistrationCode(): RegistrationCodeDTO = officeService.getRegistrationCode(patientService.findPatientByUid(currentUid()).id!!)
}
