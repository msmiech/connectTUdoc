package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.dto.RegistrationCodeDTO

interface OfficeService {

    fun findAllOffices(): List<OfficeDTO>

    fun findOfficesByName(name: String): List<OfficeDTO>

    fun findOfficeById(id: Long): OfficeDTO

    /** The user becomes a doctor of the new office. */
    fun createOffice(office: OfficeDTO, uid: String): OfficeDTO

    /** For doctors of the office. */
    fun deleteOfficeById(id: Long, uid: String)

    /**
     * For doctors of the office. Address, office hours and staff stay as they are if [office] leaves them out.
     * The ID of the login identifies staff. People who work at another office cannot be added.
     */
    fun updateOffice(office: OfficeDTO, uid: String): OfficeDTO

    /** The office where this person works. */
    fun findOfficeByMedicalWorker(medicalWorker: MedicalWorkerDTO): OfficeDTO

    /** Offices where the patient is registered. */
    fun getOfficesByPatient(patient: PatientDTO?): List<OfficeDTO>

    fun getOfficeBySearchTextDoctorNameOnly(searchText: String): List<OfficeDTO>

    fun getOfficeBySearchTextOfficeNameOnly(searchText: String): List<OfficeDTO>

    fun getOfficeBySearchTextSpecialityNameOnly(searchText: String): List<OfficeDTO>

    fun getPatientsByOfficeId(id: Long): List<PatientDTO>

    /** For staff. Patients who have an appointment at the office but are not registered there. */
    fun getUnconfirmedPatients(id: Long, uid: String): List<PatientDTO>

    /** For staff. Registers the patient, who proves their presence with the [code] from [getRegistrationCode]. */
    fun addPatientToOffice(officeId: Long, patientId: Long, code: RegistrationCodeDTO, uid: String)

    /** For staff. */
    fun deleteAppointmentsByOfficeANDPatient(officeId: Long, patientId: Long, uid: String)

    /** Creates a new code, which is valid for five minutes and replaces the last one. */
    fun getRegistrationCode(patientId: Long): RegistrationCodeDTO
}
