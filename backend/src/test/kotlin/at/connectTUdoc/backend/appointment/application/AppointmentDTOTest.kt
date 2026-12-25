package at.connectTUdoc.backend.appointment.application

import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.utils.AbstractDTOTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * This test class contains the test cases for the specific DTO
 */
class AppointmentDTOTest : AbstractDTOTest() {

    @Test
    fun convertToDto_Correct() {
        val appointment = TestUtilsMedConnect.getSingleAppointment()
        appointment.office = TestUtilsMedConnect.getSingleOffice()

        val dto = TestUtilsMedConnect.getSingleAppointmentDTO()
        dto.office = TestUtilsMedConnect.getSingleOfficeDTO()

        assertEquals(modelMapper.map(appointment, AppointmentDTO::class.java), dto)
    }

    @Test
    fun convertDtoToEntity_Correct() {
        assertEquals(modelMapper.map(TestUtilsMedConnect.getSingleAppointmentDTO(), Appointment::class.java), TestUtilsMedConnect.getSingleAppointment())
    }
}
