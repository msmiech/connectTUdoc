package at.connectTUdoc.backend.service;

import at.connectTUdoc.backend.dao.*;
import at.connectTUdoc.backend.dto.AppointmentDTO;
import at.connectTUdoc.backend.model.Appointment;
import at.connectTUdoc.backend.service.impl.AppointmentServiceImpl;
import at.connectTUdoc.backend.service.impl.OfficeServiceImpl;
import at.connectTUdoc.backend.service.impl.PatientServiceImpl;
import at.connectTUdoc.backend.utils.TestUtilsMedConnect;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Bean;
import at.connectTUdoc.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
@ExtendWith(SpringExtension.class)
public class AppointmentServiceTest {
    @MockitoBean
    MedicalWorkerRepository medicalWorkerRepository;

    @MockitoBean
    private SpecialityRepository specialityRepository;

    @MockitoBean
    private FirebaseService firebaseService;

    @MockitoBean
    private PatientRepository patientRepository;

    @MockitoBean
    ChatThreadRepository chatThreadRepository;


    @TestConfiguration
    static class AppointmentServiceTestContextConfiguration {
        @Bean
        public OfficeService officeService() {
            return new OfficeServiceImpl();
        }

        @Bean
        public PatientService patientService() {
            return new PatientServiceImpl();
        }


        @Bean
        public AppointmentService appointmentService() {
            return new AppointmentServiceImpl();
        }

        @Bean
        public ModelMapper modelMapper() {
            return new ModelMapper();
        }
    }

    @Autowired
    AppointmentService appointmentService;


    @MockitoBean
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private OfficeRepository officeRepository;

    @Autowired
    ModelMapper modelMapper;


    @Test
    public void deleteAppointmentById_shouldDeleteAppointmentWithId() {
        Mockito.when(appointmentRepository.existsById(1L)).thenReturn(true);
        Mockito.doNothing().when(appointmentRepository).deleteById(1L);

        appointmentService.deleteAppointmentById(1L);
    }

    @Test
    public void getAppointmentsBetweenDatesByOffice_shouldThrowResourceNotFoundException() {
        Mockito.when(officeRepository.findById(27L))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(ResourceNotFoundException.class, () -> this.appointmentService.getAppointmentBetweenDatesByOffice(27L, "1.12.2018","28.02.2019"));
    }

    @Test
    public void getAppointmentsBetweenDateByOffice_shourldReturnAnAppointment() {
        Appointment appointment = new Appointment();
        appointment.setId(6L);
        appointment.setAppointmentBegin(LocalDateTime.of(2017,2,11,11,11));
        appointment.setAppointmentEnd(LocalDateTime.of(2017,2,11,12,11));

        Mockito.when(officeRepository.findById(5L))
                .thenReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()));
        Mockito.when(appointmentRepository.getAppointmentsBetweenDatesByOffice(TestUtilsMedConnect.getSingleOffice(),LocalDateTime.of(2017,2,1,0,0,0,0),LocalDateTime.of(2017,2,15,23,59,59,999999999))).
                thenReturn(List.of(appointment));

        List<AppointmentDTO> appointments = this.appointmentService.getAppointmentBetweenDatesByOffice(5L, "01-02-2017","15-02-2017");
        Assertions.assertEquals(1,appointments.size());
        Assertions.assertEquals(Long.valueOf(6L),appointments.get(0).getId());

        Assertions.assertEquals(LocalDateTime.of(2017,2,11,11,11),appointments.get(0).getAppointmentBegin());
        Assertions.assertEquals(LocalDateTime.of(2017,2,11,12,11),appointments.get(0).getAppointmentEnd());

    }

    @Test
    public void getAppointmentsBetweenDateByOffice_shouldReturnEmptyList() {
        Appointment appointment = new Appointment();
        appointment.setId(6L);
        appointment.setAppointmentBegin(LocalDateTime.of(2017,2,11,11,11));
        appointment.setAppointmentEnd(LocalDateTime.of(2017,2,11,12,11));

        Mockito.when(officeRepository.findById(5L))
                .thenReturn(Optional.of(TestUtilsMedConnect.getSingleOffice()));
        Mockito.when(appointmentRepository.getAppointmentsBetweenDatesByOffice(TestUtilsMedConnect.getSingleOffice(),LocalDateTime.of(2017,2,1,12,0),LocalDateTime.of(2017,2,15,11,0))).
                thenReturn(new ArrayList<Appointment>());

        List<AppointmentDTO> appointments =  this.appointmentService.getAppointmentBetweenDatesByOffice(5L, "01-02-2017","15-02-2017");
        Assertions.assertEquals(0,appointments.size());
    }

}
