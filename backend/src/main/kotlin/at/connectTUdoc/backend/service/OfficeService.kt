package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.dto.RegistrationCodeDTO

interface OfficeService {

    fun findAllOffices(): List<OfficeDTO>

    fun findOfficesByName(name: String): List<OfficeDTO>

    fun findOfficeById(id: Long): OfficeDTO

    fun createOffice(office: OfficeDTO?): OfficeDTO

    fun deleteOfficeById(id: Long)

    /** Keeps the stored appointments; those in [office] are ignored. */
    fun updateOffice(office: OfficeDTO): OfficeDTO

    fun deleteAllOffices()

    /** The office where this person works. */
    fun findOfficeByMedicalWorker(medicalWorker: MedicalWorkerDTO): OfficeDTO

    /** Offices where the patient is registered. */
    fun getOfficesByPatient(patient: PatientDTO?): List<OfficeDTO>

    fun getOfficeBySearchTextDoctorNameOnly(searchText: String): List<OfficeDTO>

    fun getOfficeBySearchTextOfficeNameOnly(searchText: String): List<OfficeDTO>

    fun getOfficeBySearchTextSpecialityNameOnly(searchText: String): List<OfficeDTO>

    fun getPatientsByOfficeId(id: Long): List<PatientDTO>

    /** Patients who have an appointment at the office but are not registered there. */
    fun getUnconfirmedPatients(id: Long): List<PatientDTO>

    /** Registers the patient, who proves their presence with the [code] from [getRegistrationCode]. */
    fun addPatientToOffice(officeId: Long, patientId: Long, code: RegistrationCodeDTO)

    fun deleteAppointmentsByOfficeANDPatient(officeId: Long, patientId: Long)

    /** Creates a new code, which is valid for five minutes and replaces the last one. */
    fun getRegistrationCode(patientId: Long): RegistrationCodeDTO
}
