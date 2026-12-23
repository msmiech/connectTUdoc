package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.AppointmentDTO
import at.connectTUdoc.backend.model.Office

interface AppointmentService {

    fun findAppointmentsByOffice(office: Office): List<AppointmentDTO>

    /** Free half hours on this day, which is written as dd-MM-yyyy. Weekends have none. */
    fun getAvailableAppointmentsByOfficeAndDate(officeId: Long, date: String): List<AppointmentDTO>

    /** Only appointments that have not begun yet. */
    fun getAllAppointmentsOfLoggedInUser(): List<AppointmentDTO>

    /** Books for the patient who is logged in, if the appointment names nobody else. */
    fun createAppointment(appointment: AppointmentDTO): AppointmentDTO

    fun deleteAppointmentById(id: Long)

    /** Changes begin and end, nothing else. */
    fun updateAppointment(appointment: AppointmentDTO): AppointmentDTO

    /** Both days are included and written as dd-MM-yyyy. */
    fun getAppointmentBetweenDatesByOffice(officeId: Long, startDate: String, endDate: String): List<AppointmentDTO>
}
