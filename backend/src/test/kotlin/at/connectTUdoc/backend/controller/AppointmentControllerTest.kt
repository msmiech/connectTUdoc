package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.controller.abstracts.AbstractWebTest
import at.connectTUdoc.backend.dto.AppointmentDTO
import at.connectTUdoc.backend.dto.OfficeDTO
import at.connectTUdoc.backend.dto.OfficeHourDTO
import at.connectTUdoc.backend.model.DayType
import at.connectTUdoc.backend.service.FirebaseService
import com.google.firebase.auth.UserRecord
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import tools.jackson.core.type.TypeReference

private const val URI_BASIC_APPOINTMENT = "/appointment"
private const val URI_APPOINTMENT_BY_OFFICE = "/appointment/office"
private const val URI_AVAILABLE_APPOINTMENTS = "/appointment/available/"

/**
 * This class hold the controller tests
 */
class AppointmentControllerTest : AbstractWebTest() {

    @MockitoBean
    private lateinit var authentication: Authentication

    @MockitoBean
    private lateinit var securityContext: SecurityContext

    @MockitoBean
    private lateinit var firebaseService: FirebaseService

    @MockitoBean
    private lateinit var userRecord: UserRecord

    private fun logInAs(uid: String) {
        given(authentication.name).willReturn(uid)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
    }

    @Test
    fun deleteAppointment_Returns404IfAppointmentDoesNotExist() {
        logInAs("test-patient-01")
        assertEquals(404, mvc.perform(MockMvcRequestBuilders.delete(URI_BASIC_APPOINTMENT + "/" + 999)).andReturn().response.status)
    }

    @Test
    fun deleteAppointment_DeletesAppointmentWithId1() {
        logInAs("test-patient-01")
        val mvcResult = mvc.perform(MockMvcRequestBuilders.delete(URI_BASIC_APPOINTMENT + "/" + 1)).andReturn()
        val status = mvcResult.response.status
        assertEquals(200, status)
    }

    @Test
    fun getAppointmentsByOffice_ReturnsAppointmentWithId1() {
        logInAs("test-staff-01")
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_APPOINTMENT_BY_OFFICE + "/" + 1 + "?start=01-12-2018&end=28-02-2019")).andReturn()
        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("""[{"id":1,"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"patient":{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},"appointmentBegin":"2018-12-10 11:00","appointmentEnd":"2018-12-10 11:30","patientName":null},{"id":5,"office":{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},"patient":{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},"appointmentBegin":"2018-12-10 09:30","appointmentEnd":"2018-12-10 10:00","patientName":null}]""", content)
    }

    @Test
    fun getAppointmentsByOffice_throwsResourceNotFoundException() {
        logInAs("test-staff-01")
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_APPOINTMENT_BY_OFFICE + "/" + 6 + "?start=01-12-2018&end=28-02-2019")).andReturn()
        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun getAppointmentsByOffice_ReturnsEmptyArray() {
        logInAs("test-staff-01")
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_APPOINTMENT_BY_OFFICE + "/" + 1 + "?start=01-12-2013&end=28-02-2013")).andReturn()
        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("[]", content)
    }

    @Test
    fun updateAppointment_ErrorDueToAppointmentInThePast() {
        logInAs("test-patient-01")
        val appointmentDTO = AppointmentDTO()
        appointmentDTO.id = 1L
        appointmentDTO.appointmentBegin = LocalDateTime.of(2019, 1, 9, 14, 0)
        appointmentDTO.appointmentEnd = LocalDateTime.of(2019, 1, 9, 14, 30)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.put(URI_BASIC_APPOINTMENT)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(mapToJson(appointmentDTO))).andReturn()

        val status = mvcResult.response.status
        assertEquals(400, status)
        assertEquals(mvcResult.response.errorMessage, "Termin muss in der Zukunft sein.")
    }

    @Test
    fun updateAppointment_UpdatesAppointment() {
        logInAs("test-patient-01")
        val appointmentDTO = AppointmentDTO()
        appointmentDTO.id = 4L
        appointmentDTO.appointmentBegin = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(14).withMinute(0).withSecond(0).withNano(0)
        appointmentDTO.appointmentEnd = appointmentDTO.appointmentBegin!!.plusMinutes(30)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.put(URI_BASIC_APPOINTMENT)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(mapToJson(appointmentDTO))).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)

        val content = mvcResult.response.contentAsString
        val updatedAppointment = mapFromJson(content, AppointmentDTO::class.java)

        assertEquals(appointmentDTO.appointmentBegin, updatedAppointment.appointmentBegin)
        assertEquals(appointmentDTO.appointmentEnd, updatedAppointment.appointmentEnd)
    }

    @Test
    fun postSignupForAppointment_ErrorDueToAppointmentInThePast() {
        logInAs("test-patient-01")
        val appointmentDTO = AppointmentDTO()
        appointmentDTO.office = OfficeDTO().apply { id = 4 }
        appointmentDTO.patientName = "Max Musterman"
        appointmentDTO.appointmentBegin = LocalDateTime.of(2019, 1, 9, 14, 0)
        appointmentDTO.appointmentEnd = LocalDateTime.of(2019, 1, 9, 14, 30)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(URI_BASIC_APPOINTMENT)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(mapToJson(appointmentDTO))).andReturn()

        val status = mvcResult.response.status
        assertEquals(400, status)
        assertEquals(mvcResult.response.errorMessage, "Termin muss in der Zukunft sein.")
    }

    @Test
    fun postSignupForAppointment_CreatesNewAppointment() {
        logInAs("test-patient-01")
        val officeDTO = OfficeDTO()
        val officehours = mutableListOf<OfficeHourDTO>()
        officeDTO.id = 4L

        val officeHourDTO1 = OfficeHourDTO()
        officeHourDTO1.id = 16L
        officeHourDTO1.daytype = DayType.DIENSTAG
        officeHourDTO1.beginTime = LocalTime.of(9, 0)
        officeHourDTO1.endTime = LocalTime.of(13, 0)
        officehours.add(officeHourDTO1)
        val officeHourDTO2 = OfficeHourDTO()
        officeHourDTO2.id = 17L
        officeHourDTO2.daytype = DayType.MITTWOCH
        officeHourDTO2.beginTime = LocalTime.of(9, 0)
        officeHourDTO2.endTime = LocalTime.of(12, 0)
        officehours.add(officeHourDTO2)
        val officeHourDTO3 = OfficeHourDTO()
        officeHourDTO3.id = 18L
        officeHourDTO3.daytype = DayType.MITTWOCH
        officeHourDTO3.beginTime = LocalTime.of(14, 0)
        officeHourDTO3.endTime = LocalTime.of(18, 0)
        officehours.add(officeHourDTO3)
        officeDTO.setOfficehours(officehours)

        val appointmentDTO = AppointmentDTO()
        appointmentDTO.office = officeDTO
        appointmentDTO.patientName = "Max Musterman"
        appointmentDTO.appointmentBegin = LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).withHour(14).withMinute(0).withSecond(0).withNano(0)
        appointmentDTO.appointmentEnd = appointmentDTO.appointmentBegin!!.plusMinutes(30)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(URI_BASIC_APPOINTMENT)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(mapToJson(appointmentDTO))).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)

        val content = mvcResult.response.contentAsString
        assertEquals("true", content)
    }
    @Test
    fun getAllAvailableAppointmentsByDateAndOffice_ThrowsResourceNotFoundException() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_AVAILABLE_APPOINTMENTS + 7 + "/09-01-2018")).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun getAllAvailableAppointmentsByDateAndOffice_EmptyArrayOutsideOfficeHours() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_AVAILABLE_APPOINTMENTS + 4 + "/10-01-2019")).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("[]", content)
    }

    @Test
    fun getAllAvailableAppointmentsByDateAndOffice_ReturnsArrayOfAvailableAppointments() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_AVAILABLE_APPOINTMENTS + 4 + "/12-12-2018")).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        val appointments = objectMapper.readValue(content, object : TypeReference<List<AppointmentDTO>>() {})
        assertEquals(13, appointments.size)
        assertEquals(LocalDateTime.of(2018, 12, 12, 9, 0), appointments[0].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 9, 30), appointments[0].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 9, 30), appointments[1].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 10, 0), appointments[1].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 10, 0), appointments[2].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 10, 30), appointments[2].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 10, 30), appointments[3].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 11, 0), appointments[3].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 11, 0), appointments[4].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 11, 30), appointments[4].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 11, 30), appointments[5].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 12, 0), appointments[5].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 14, 0), appointments[6].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 14, 30), appointments[6].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 14, 30), appointments[7].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 15, 0), appointments[7].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 15, 0), appointments[8].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 15, 30), appointments[8].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 16, 0), appointments[9].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 16, 30), appointments[9].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 16, 30), appointments[10].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 17, 0), appointments[10].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 17, 0), appointments[11].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 17, 30), appointments[11].appointmentEnd)
        assertEquals(LocalDateTime.of(2018, 12, 12, 17, 30), appointments[12].appointmentBegin)
        assertEquals(LocalDateTime.of(2018, 12, 12, 18, 0), appointments[12].appointmentEnd)
    }
}
