package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dao.*
import at.connectTUdoc.backend.exception.ResourceNotFoundException
import at.connectTUdoc.backend.model.Appointment
import at.connectTUdoc.backend.service.impl.AppointmentServiceImpl
import at.connectTUdoc.backend.service.impl.OfficeServiceImpl
import at.connectTUdoc.backend.service.impl.PatientServiceImpl
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import java.time.LocalDateTime
import java.util.Optional
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willDoNothing
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@SpringJUnitConfig(OfficeServiceImpl::class, PatientServiceImpl::class, AppointmentServiceImpl::class, ModelMapper::class)
class AppointmentServiceTest {
    @MockitoBean
    private lateinit var medicalWorkerRepository: MedicalWorkerRepository

    @MockitoBean
    private lateinit var specialityRepository: SpecialityRepository

    @MockitoBean
    private lateinit var firebaseService: FirebaseService

    @MockitoBean
    private lateinit var patientRepository: PatientRepository

    @MockitoBean
    private lateinit var chatThreadRepository: ChatThreadRepository

    @Autowired
    private lateinit var appointmentService: AppointmentService

    @MockitoBean
    private lateinit var appointmentRepository: AppointmentRepository

    @MockitoBean
    private lateinit var officeRepository: OfficeRepository

    @Autowired
    private lateinit var modelMapper: ModelMapper

    @Test
    fun deleteAppointmentById_shouldDeleteAppointmentWithId() {
        given(appointmentRepository.existsById(1L)).willReturn(true)
        willDoNothing().given(appointmentRepository).deleteById(1L)

        appointmentService.deleteAppointmentById(1L)
    }

    @Test
    fun getAppointmentsBetweenDatesByOffice_shouldThrowResourceNotFoundException() {
        given(officeRepository.findById(27L))
            .willReturn(Optional.empty())

        assertThrows<ResourceNotFoundException> { this.appointmentService.getAppointmentBetweenDatesByOffice(27L, "1.12.2018", "28.02.2019") }
    }

    @Test
    fun getAppointmentsBetweenDateByOffice_shourldReturnAnAppointment() {
        val appointment = Appointment()
        appointment.id = 6L
        appointment.appointmentBegin = LocalDateTime.of(2017, 2, 11, 11, 11)
        appointment.appointmentEnd = LocalDateTime.of(2017, 2, 11, 12, 11)

        given(officeRepository.findById(5L))
            .willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(appointmentRepository.getAppointmentsBetweenDatesByOffice(TestUtilsMedConnect.getSingleOffice(), LocalDateTime.of(2017, 2, 1, 0, 0, 0, 0), LocalDateTime.of(2017, 2, 15, 23, 59, 59, 999999999)))
            .willReturn(listOf(appointment))

        val appointments = this.appointmentService.getAppointmentBetweenDatesByOffice(5L, "01-02-2017", "15-02-2017")
        assertEquals(1, appointments.size)
        assertEquals(6L, appointments[0].id)

        assertEquals(LocalDateTime.of(2017, 2, 11, 11, 11), appointments[0].appointmentBegin)
        assertEquals(LocalDateTime.of(2017, 2, 11, 12, 11), appointments[0].appointmentEnd)
    }

    @Test
    fun getAppointmentsBetweenDateByOffice_shouldReturnEmptyList() {
        val appointment = Appointment()
        appointment.id = 6L
        appointment.appointmentBegin = LocalDateTime.of(2017, 2, 11, 11, 11)
        appointment.appointmentEnd = LocalDateTime.of(2017, 2, 11, 12, 11)

        given(officeRepository.findById(5L))
            .willReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()))
        given(appointmentRepository.getAppointmentsBetweenDatesByOffice(TestUtilsMedConnect.getSingleOffice(), LocalDateTime.of(2017, 2, 1, 12, 0), LocalDateTime.of(2017, 2, 15, 11, 0)))
            .willReturn(emptyList())

        val appointments = this.appointmentService.getAppointmentBetweenDatesByOffice(5L, "01-02-2017", "15-02-2017")
        assertEquals(0, appointments.size)
    }
}
