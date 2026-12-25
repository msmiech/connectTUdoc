package at.connectTUdoc.backend.utils

import at.connectTUdoc.backend.appointment.application.AppointmentDTO
import at.connectTUdoc.backend.appointment.domain.Appointment
import at.connectTUdoc.backend.chat.application.ChatAttachmentDTO
import at.connectTUdoc.backend.chat.application.ChatMessageDTO
import at.connectTUdoc.backend.chat.application.ChatThreadDTO
import at.connectTUdoc.backend.chat.domain.ChatMessage
import at.connectTUdoc.backend.chat.domain.ChatThread
import at.connectTUdoc.backend.medicine.application.MedicineDTO
import at.connectTUdoc.backend.medicine.domain.Medicine
import at.connectTUdoc.backend.office.application.AddressDTO
import at.connectTUdoc.backend.office.application.MedicalWorkerDTO
import at.connectTUdoc.backend.office.application.OfficeDTO
import at.connectTUdoc.backend.office.application.OfficeHourDTO
import at.connectTUdoc.backend.office.application.SpecialityDTO
import at.connectTUdoc.backend.office.domain.Address
import at.connectTUdoc.backend.office.domain.DayType
import at.connectTUdoc.backend.office.domain.MedWorkerType
import at.connectTUdoc.backend.office.domain.MedicalWorker
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.office.domain.OfficeHour
import at.connectTUdoc.backend.office.domain.Speciality
import at.connectTUdoc.backend.patient.application.PatientDTO
import at.connectTUdoc.backend.patient.domain.Patient
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * The objects that the tests work with. Every call creates new ones, so a test may change them.
 */
object TestUtilsMedConnect {

    fun getSingleMedicine() = Medicine().apply {
        id = "1329497"
        name = "Seractil forte 400mg-Filmtabletten"
    }

    fun getSingleMedicineDTO() = MedicineDTO().apply {
        id = "1329497"
        name = "Seractil forte 400mg-Filmtabletten"
    }

    fun getSingleSpeciality() = speciality(7)

    fun getSingleSpecialityDTO() = specialityDTO(7)

    private fun speciality(id: Long) = Speciality().apply {
        this.id = id
        specialityName = "Human"
    }

    private fun specialityDTO(id: Long) = SpecialityDTO().apply {
        this.id = id
        specialityName = "Human"
    }

    fun getSingleMedicalWorker() = medicalWorker(7)

    fun getSingleMedicalWorkerDTO() = medicalWorkerDTO(7)

    /** @return as many doctors as asked for, with the IDs 7, 8, 9 ... */
    fun getMedicalWorkers(number: Int) = MutableList(number) { i ->
        medicalWorker(7L + i).apply { uid = "uid$id" }
    }

    private fun getMedicalWorkerDTOs(number: Int) = MutableList(number) { i ->
        medicalWorkerDTO(7L + i).apply { uid = "uid$id" }
    }

    private fun medicalWorker(id: Long) = MedicalWorker().apply {
        this.id = id
        seteMail("test@test.example")
        type = MedWorkerType.DOCTOR
        specialities = mutableListOf(speciality(id))
        firstName = "Marcus"
        lastName = "Dracula"
        posTitle = "ire"
        preTitle = "Vamp"
    }

    private fun medicalWorkerDTO(id: Long) = MedicalWorkerDTO().apply {
        this.id = id
        eMail = "test@test.example"
        type = MedWorkerType.DOCTOR
        specialities = mutableListOf(specialityDTO(id))
        firstName = "Marcus"
        lastName = "Dracula"
        posTitle = "ire"
        preTitle = "Vamp"
    }

    fun getSingleAddress() = Address().apply {
        id = 5
        city = "Test 1"
        country = "Austria"
        door = "1"
        floor = "7"
        number = "12"
        place = "Vienna"
        street = "Wimbledon"
        zip = 1235
    }

    fun getSingleAddressDTO() = AddressDTO().apply {
        id = 5
        city = "Test 1"
        country = "Austria"
        door = "1"
        floor = "7"
        number = "12"
        place = "Vienna"
        street = "Wimbledon"
        zip = 1235
    }

    /** @return Monday from 07:00 to 12:00 */
    fun getSingleOfficeHour() = getSingleOfficeHour("07:00", "12:00", DayType.MONTAG)

    fun getSingleOfficeHour(beginTime: String, endTime: String, dayType: DayType) =
        officeHour(19, LocalTime.parse(beginTime), LocalTime.parse(endTime), dayType)

    fun getSingleOfficeHourDTO() = officeHourDTO(19, LocalTime.of(7, 0), LocalTime.of(12, 0), DayType.MONTAG)

    private fun officeHours() = mutableListOf(
        officeHour(19, LocalTime.of(7, 0), LocalTime.of(12, 0), DayType.MONTAG),
        officeHour(20, LocalTime.of(13, 0), LocalTime.of(16, 0), DayType.MONTAG),
        officeHour(21, LocalTime.of(8, 0), LocalTime.of(11, 0), DayType.DIENSTAG),
        officeHour(22, LocalTime.of(13, 0), LocalTime.of(18, 0), DayType.DONNERSTAG)
    )

    private fun officeHourDTOs() = mutableListOf(
        officeHourDTO(19, LocalTime.of(7, 0), LocalTime.of(12, 0), DayType.MONTAG),
        officeHourDTO(20, LocalTime.of(13, 0), LocalTime.of(16, 0), DayType.MONTAG),
        officeHourDTO(21, LocalTime.of(8, 0), LocalTime.of(11, 0), DayType.DIENSTAG),
        officeHourDTO(22, LocalTime.of(13, 0), LocalTime.of(18, 0), DayType.DONNERSTAG)
    )

    private fun officeHour(id: Long, beginTime: LocalTime, endTime: LocalTime, dayType: DayType) = OfficeHour().apply {
        this.id = id
        this.beginTime = beginTime
        this.endTime = endTime
        daytype = dayType
    }

    private fun officeHourDTO(id: Long, beginTime: LocalTime, endTime: LocalTime, dayType: DayType) = OfficeHourDTO().apply {
        this.id = id
        this.beginTime = beginTime
        this.endTime = endTime
        daytype = dayType
    }

    /** @return an office with one appointment, four office hours and three doctors */
    fun getSingleOffice() = getOffices(1).first()

    /** @return as many offices as asked for, with the IDs 5, 6, 7 ... */
    fun getOffices(number: Int) = MutableList(number) { i ->
        officeWithoutAppointments(5L + i).also { office ->
            office.appointments = mutableListOf(appointment().also { it.office = office })
        }
    }

    fun getSingleOfficeDTO() = getSingleOfficeDTOWithoutAppointments().also { office ->
        office.appointments = mutableListOf(getSingleAppointmentDTO().also { it.office = office })
    }

    private fun officeWithoutAppointments(id: Long) = Office().apply {
        this.id = id
        address = getSingleAddress()
        email = "office@hugo.example"
        fax = "02658 741258"
        name = "Arztpraxis"
        phone = "125478"
        setOfficeHours(officeHours())
        officeWorkers = getMedicalWorkers(3)
    }

    fun getSingleOfficeDTOWithoutAppointments() = OfficeDTO().apply {
        id = 5
        address = getSingleAddressDTO()
        email = "office@hugo.example"
        fax = "02658 741258"
        name = "Arztpraxis"
        phone = "125478"
        setOfficehours(officeHourDTOs())
        officeWorkers = getMedicalWorkerDTOs(3)
    }

    fun getSingleAppointment() = appointment().apply { office = officeWithoutAppointments(5) }

    fun getSingleAppointmentDTO() = AppointmentDTO().apply {
        id = 6
        appointmentBegin = LocalDateTime.of(2017, 2, 11, 11, 11)
        appointmentEnd = LocalDateTime.of(2017, 2, 11, 12, 11)
        office = getSingleOfficeDTOWithoutAppointments()
    }

    private fun appointment() = Appointment().apply {
        id = 6
        appointmentBegin = LocalDateTime.of(2017, 2, 11, 11, 11)
        appointmentEnd = LocalDateTime.of(2017, 2, 11, 12, 11)
    }

    fun getPatient1() = Patient().apply {
        uid = "987654321"
        seteMail("andreas@huber.example")
        firstName = "Andread"
        lastName = "Huber"
        posTitle = ""
        preTitle = "Dr."
        svnr = "1234567890"
    }

    fun getPatient1DTO() = PatientDTO().apply {
        uid = "987654321"
        eMail = "andreas@huber.example"
        firstName = "Andread"
        lastName = "Huber"
        posTitle = ""
        preTitle = "Dr."
        svnr = "1234567890"
    }

    fun getPatient2() = Patient().apply {
        uid = "123456789"
        seteMail("manni@mueller.example")
        firstName = "Manni"
        lastName = "Mueller"
        posTitle = "Bsc."
        preTitle = ""
        svnr = "0987654321"
    }

    fun getPatient2DTO() = PatientDTO().apply {
        uid = "123456789"
        eMail = "manni@mueller.example"
        firstName = "Manni"
        lastName = "Mueller"
        posTitle = "Bsc."
        preTitle = ""
        svnr = "0987654321"
    }

    fun getChatThread1() = ChatThread(getPatient1(), getSingleOffice()).apply { id = 1 }

    fun getChatThread2() = ChatThread(getPatient2(), getSingleOffice()).apply { id = 2 }

    fun getChatThread1DTO() = ChatThreadDTO().apply {
        id = 1
        office = getSingleOfficeDTO()
        patient = getPatient1DTO()
    }

    fun getChatThread2DTO() = ChatThreadDTO().apply {
        id = 2
        office = getSingleOfficeDTO()
        patient = getPatient2DTO()
    }

    fun getMessageEarlier() = ChatMessage().apply {
        id = 3
        chatThread = getChatThread1()
        createDateTime = LocalDateTime.of(2018, 12, 9, 22, 0)
        message = "Test patient message 1"
        chatAttachment = ""
        patientMessage = true
        chatAttachmentPresent = true
    }

    fun getMessageLater() = ChatMessage().apply {
        id = 1
        chatThread = getChatThread1()
        createDateTime = LocalDateTime.of(2018, 12, 9, 23, 0)
        message = "Test office message 1"
        chatAttachment = ""
        patientMessage = false
        chatAttachmentPresent = true
    }

    fun getOtherMessage() = ChatMessage().apply {
        id = 2
        chatThread = getChatThread2()
        createDateTime = LocalDateTime.of(2018, 12, 9, 22, 1)
        message = "Test office message 1"
        chatAttachment = ""
        patientMessage = false
        chatAttachmentPresent = true
    }

    fun getMessageEarlierDTO() = ChatMessageDTO().apply {
        id = 3
        chatThread = getChatThread1DTO()
        createDateTime = LocalDateTime.of(2018, 12, 9, 22, 0)
        message = "Test patient message 1"
        chatAttachment = ChatAttachmentDTO()
        patientMessage = true
        chatAttachmentPresent = true
    }

    fun getMessageLaterDTO() = ChatMessageDTO().apply {
        id = 1
        chatThread = getChatThread1DTO()
        createDateTime = LocalDateTime.of(2018, 12, 9, 23, 0)
        message = "Test office message 1"
        chatAttachment = ChatAttachmentDTO()
        patientMessage = false
        chatAttachmentPresent = true
    }
}
