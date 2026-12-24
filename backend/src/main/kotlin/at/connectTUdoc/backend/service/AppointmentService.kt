package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.AppointmentDTO

/**
 * Appointments of patients at offices.
 *
 * Functions with a `uid` only work for users who may see the data. For everyone else, it does not exist.
 */
interface AppointmentService {

    /** Free half hours on this day, which is written as dd-MM-yyyy. Weekends have none. */
    fun getAvailableAppointmentsByOfficeAndDate(officeId: Long, date: String): List<AppointmentDTO>

    /** Only appointments that have not begun yet. */
    fun getAllAppointmentsOfLoggedInUser(): List<AppointmentDTO>

    /** Always adds a new appointment. Books for the patient who is logged in, if the appointment names nobody else. */
    fun createAppointment(appointment: AppointmentDTO): AppointmentDTO

    /** For the patient and the staff of the office. */
    fun deleteAppointmentById(id: Long, uid: String)

    /** Changes begin and end, nothing else. For the patient and the staff of the office. */
    fun updateAppointment(appointment: AppointmentDTO, uid: String): AppointmentDTO

    /** For the staff of the office. Both days are included and written as dd-MM-yyyy. */
    fun getAppointmentBetweenDatesByOffice(officeId: Long, startDate: String, endDate: String, uid: String): List<AppointmentDTO>
}
