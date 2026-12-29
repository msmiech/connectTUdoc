package at.connectTUdoc.backend.office.adapter

import at.connectTUdoc.backend.common.application.NotificationService
import at.connectTUdoc.backend.common.application.ResourceNotFoundException
import at.connectTUdoc.backend.common.application.UserNotAuthenticatedException
import at.connectTUdoc.backend.office.application.OfficeDTO
import at.connectTUdoc.backend.office.application.RegistrationCodeDTO
import at.connectTUdoc.backend.patient.application.PatientDTO
import at.connectTUdoc.backend.utils.AbstractWebTest
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

private const val URI_FIND_ALL_OFFICES = "/office"
private const val URI_FIND_OFFICE_BY_ID = "/office/"
private const val URI_CREATE_NEW_OFFICE = "/office"
private const val URI_DELETE_OFFICE_BY_ID = "/office/"
private const val URI_UPDATE_OFFICE = "/office"
private const val URI_GET_PATIENT_OFFICES = "/office/patientOffices"
private const val URI_GET_MEDICALWORKER_OFFICES = "/office/searchOfficeByLoggedInMedicalUser"
private const val URI_GET_PATIENTS_OF_OFFICE = "/office/officePatients"
private const val URI_FIND_OFFICE_BY_SEARCH_TEXT = "/office/searchText/"
private const val URI_FIND_OFFICE_BY_SEARCH_TEXT_NAME_ONLY = "/office/searchTextNameOnly/"
private const val URI_FIND_OFFICE_BY_SEARCH_TEXT_SPECIALITY_ONLY = "/office/searchTextSpecialityNameOnly/"
private const val URI_FIND_OFFICE_BY_SEARCH_TEXT_DOCTOR_NAME_ONLY = "/office/searchTextDoctorNameOnly/"
private const val URI_FIND_OFFICE_BY_MEDICAL_WORKER_ID = "/office/searchOfficeByMedicalWorker/"
private const val URI_GET_REGISTRATIONCODE = "/office/patient/registrationcode"
private const val UID_FOR_PATIENT_WITH_ID_1 = "test-patient-01"
private const val UID_FOR_PATIENT_WITH_ID_2 = "test-patient-02"
private const val UID_FOR_PATIENT_WITH_ID_3 = "test-patient-03"
private const val UID_FOR_MEDICALWORKER_WITH_ID_1 = "test-staff-01"

/**
 * This class contains the office controller web testing cases, such as searching offices (FR-01) and joining one (FR-04)
 */
class OfficeControllerTest : AbstractWebTest() {

    @MockitoBean
    private lateinit var authentication: Authentication

    @MockitoBean
    private lateinit var securityContext: SecurityContext

    @MockitoBean
    private lateinit var notificationService: NotificationService

    private fun logInAs(uid: String) {
        given(authentication.name).willReturn(uid)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
    }

    @Test
    fun findAllOffices_shouldFind4Offices() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_FIND_ALL_OFFICES)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("""[{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},{"id":2,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":2,"street":"Loewengasse","number":"5","door":"7","floor":"7","place":"Vienna","zip":1030,"city":"Vienna","country":"Austria"},"email":"dagobert@duck.example","officehours":[{"id":5,"beginTime":"09:00","endTime":"12:00","daytype":"DIENSTAG"},{"id":6,"beginTime":"14:00","endTime":"17:00","daytype":"DIENSTAG"},{"id":7,"beginTime":"09:30","endTime":"13:30","daytype":"MITTWOCH"},{"id":8,"beginTime":"08:00","endTime":"12:00","daytype":"DONNERSTAG"},{"id":9,"beginTime":"14:00","endTime":"16:00","daytype":"DONNERSTAG"},{"id":10,"beginTime":"13:00","endTime":"18:00","daytype":"FREITAG"}],"officeWorkers":[{"id":3,"uid":"test-staff-03","preTitle":"MSc","firstName":"Berta","lastName":"Hadel","posTitle":"Dr","eMail":"berta.hadel@dracu.example","specialities":[{"id":3,"specialityName":"Dentist"}],"type":"DOCTOR"},{"id":4,"uid":"test-staff-04","preTitle":"","firstName":"Mist","lastName":"Eria","posTitle":"Dipl.Ing","eMail":"mist.eria@dracu.example","specialities":[{"id":4,"specialityName":"Common Allergic"}],"type":"ASSISTANT"}]},{"id":3,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":3,"street":"Herzgasse","number":"10","door":"6","floor":"6","place":"Vienna","zip":1100,"city":"Vienna","country":"Austria"},"email":"psycho@farma.example","officehours":[{"id":11,"beginTime":"08:00","endTime":"13:00","daytype":"MONTAG"},{"id":12,"beginTime":"08:00","endTime":"13:00","daytype":"DIENSTAG"},{"id":13,"beginTime":"08:00","endTime":"13:00","daytype":"MITTWOCH"},{"id":14,"beginTime":"08:00","endTime":"13:00","daytype":"DONNERSTAG"},{"id":15,"beginTime":"08:00","endTime":"13:00","daytype":"FREITAG"}],"officeWorkers":[{"id":5,"uid":"test-staff-05","preTitle":"","firstName":"Manuel","lastName":"Meister","posTitle":"Dr.","eMail":"manuel.meister@dracu.example","specialities":[{"id":5,"specialityName":"Technician"}],"type":"DOCTOR"}]},{"id":4,"name":"Praxis Dr. Mueller","phone":"125478","fax":"02658 741258","address":{"id":4,"street":"Karlsplatz","number":"3","door":"1","floor":"1","place":"Vienna","zip":1010,"city":"Vienna","country":"Austria"},"email":"iron@man.example","officehours":[{"id":16,"beginTime":"09:00","endTime":"13:00","daytype":"DIENSTAG"},{"id":17,"beginTime":"09:00","endTime":"12:00","daytype":"MITTWOCH"},{"id":18,"beginTime":"14:00","endTime":"18:00","daytype":"MITTWOCH"}],"officeWorkers":[{"id":6,"uid":"test-staff-06","preTitle":"","firstName":"Eva","lastName":"Jung","posTitle":"Dr.","eMail":"eva.jung@dracu.example","specialities":[{"id":6,"specialityName":"Psychology"}],"type":"DOCTOR"}]}]""", content)
    }

    @Test
    fun createOffice_shouldAddNewOfficeIntoDatabase() {
        logInAs("uid7")
        val insertOffice = TestUtilsMedConnect.getSingleOfficeDTOWithoutAppointments()
        val inputJson = mapToJson(insertOffice)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(URI_CREATE_NEW_OFFICE)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(inputJson)).andReturn()

        val status = mvcResult.response.status

        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        val createdOffice = mapFromJson(content, OfficeDTO::class.java)

        assertEquals(insertOffice, createdOffice)

        assertEquals("""{"id":5,"name":"Arztpraxis","phone":"125478","fax":"02658 741258","address":{"id":5,"street":"Wimbledon","number":"12","door":"1","floor":"7","place":"Vienna","zip":1235,"city":"Test 1","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":19,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":20,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":21,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":22,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":7,"uid":"uid7","preTitle":"Vamp","firstName":"Marcus","lastName":"Dracula","posTitle":"ire","eMail":"test@test.example","specialities":[{"id":7,"specialityName":"Human"}],"type":"DOCTOR"},{"id":8,"uid":"uid8","preTitle":"Vamp","firstName":"Marcus","lastName":"Dracula","posTitle":"ire","eMail":"test@test.example","specialities":[{"id":8,"specialityName":"Human"}],"type":"DOCTOR"},{"id":9,"uid":"uid9","preTitle":"Vamp","firstName":"Marcus","lastName":"Dracula","posTitle":"ire","eMail":"test@test.example","specialities":[{"id":9,"specialityName":"Human"}],"type":"DOCTOR"}]}""", content)
    }

    @Test
    fun findOfficeByID_shouldGetOfficeWithId1() {
        val uri = URI_FIND_OFFICE_BY_ID + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()
        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]}""", content)
    }

    @Test
    fun findOfficeByID_shouldThrowResourceNotFoundExceptionWithCode404() {
        val uri = URI_FIND_OFFICE_BY_ID + 0
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()
        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun deleteOfficeById_Returns404IfOfficeDoesNotExist() {
        logInAs("test-staff-01")
        assertEquals(404, mvc.perform(MockMvcRequestBuilders.delete(URI_DELETE_OFFICE_BY_ID + 999)).andReturn().response.status)
    }

    @Test
    fun deleteOfficeById_DeletesOfficeWithId2() {
        logInAs("test-staff-03")
        val mvcResult = mvc.perform(MockMvcRequestBuilders.delete(URI_DELETE_OFFICE_BY_ID + 2)).andReturn()
        val status = mvcResult.response.status
        assertEquals(200, status)
    }

    @Test
    fun updateOffice_UpdateOfficeAndValidateWithEquals() {
        logInAs("uid7")
        val office = TestUtilsMedConnect.getSingleOfficeDTO()
        val inputJson = mapToJson(office)
        var mvcResult = mvc.perform(MockMvcRequestBuilders.post(URI_CREATE_NEW_OFFICE)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(inputJson)).andReturn()

        var status = mvcResult.response.status
        assertEquals(200, status)
        var content = mvcResult.response.contentAsString

        val createdOffice = mapFromJson(content, OfficeDTO::class.java)

        createdOffice.name = "Edited"
        createdOffice.email = "edit@edit.example"
        createdOffice.fax = "666"

        val updateJson = mapToJson(createdOffice)
        mvcResult = mvc.perform(MockMvcRequestBuilders.put(URI_UPDATE_OFFICE)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(updateJson)).andReturn()

        status = mvcResult.response.status
        assertEquals(200, status)
        content = mvcResult.response.contentAsString
        val updateOffice = mapFromJson(content, OfficeDTO::class.java)

        assertEquals(updateOffice, createdOffice)
    }

    @Test
    fun findOfficeBySearchText_shouldFind1OfficesByName() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT + "Praxis Dr. Mayer"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]}]""",
            content)
    }

    @Test
    fun findOfficeBySearchText_shouldFindTwoOfficesByDoctorName() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT + "Manuel"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":3,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":3,"street":"Herzgasse","number":"10","door":"6","floor":"6","place":"Vienna","zip":1100,"city":"Vienna","country":"Austria"},"email":"psycho@farma.example","officehours":[{"id":11,"beginTime":"08:00","endTime":"13:00","daytype":"MONTAG"},{"id":12,"beginTime":"08:00","endTime":"13:00","daytype":"DIENSTAG"},{"id":13,"beginTime":"08:00","endTime":"13:00","daytype":"MITTWOCH"},{"id":14,"beginTime":"08:00","endTime":"13:00","daytype":"DONNERSTAG"},{"id":15,"beginTime":"08:00","endTime":"13:00","daytype":"FREITAG"}],"officeWorkers":[{"id":5,"uid":"test-staff-05","preTitle":"","firstName":"Manuel","lastName":"Meister","posTitle":"Dr.","eMail":"manuel.meister@dracu.example","specialities":[{"id":5,"specialityName":"Technician"}],"type":"DOCTOR"}]}]""",
            content)
    }

    @Test
    fun findOfficeBySearchText_shouldFindOneOfficesBySpeciality() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT + "Dentist"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":2,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":2,"street":"Loewengasse","number":"5","door":"7","floor":"7","place":"Vienna","zip":1030,"city":"Vienna","country":"Austria"},"email":"dagobert@duck.example","officehours":[{"id":5,"beginTime":"09:00","endTime":"12:00","daytype":"DIENSTAG"},{"id":6,"beginTime":"14:00","endTime":"17:00","daytype":"DIENSTAG"},{"id":7,"beginTime":"09:30","endTime":"13:30","daytype":"MITTWOCH"},{"id":8,"beginTime":"08:00","endTime":"12:00","daytype":"DONNERSTAG"},{"id":9,"beginTime":"14:00","endTime":"16:00","daytype":"DONNERSTAG"},{"id":10,"beginTime":"13:00","endTime":"18:00","daytype":"FREITAG"}],"officeWorkers":[{"id":3,"uid":"test-staff-03","preTitle":"MSc","firstName":"Berta","lastName":"Hadel","posTitle":"Dr","eMail":"berta.hadel@dracu.example","specialities":[{"id":3,"specialityName":"Dentist"}],"type":"DOCTOR"},{"id":4,"uid":"test-staff-04","preTitle":"","firstName":"Mist","lastName":"Eria","posTitle":"Dipl.Ing","eMail":"mist.eria@dracu.example","specialities":[{"id":4,"specialityName":"Common Allergic"}],"type":"ASSISTANT"}]}]""",
            content)
    }

    @Test
    fun findOfficeBySearchText_shouldFindNoResult() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT + "Herberito"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("[]",
            content)
    }

    @Test
    fun findOfficeBySearchTextNameOnly_shouldFind1Office() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT_NAME_ONLY + "Mayer"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]}]""",
            content)
    }

    @Test
    fun findOfficeBySearchTextNameOnly_shouldFindNoResult() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT_NAME_ONLY + "Kapfen"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("[]",
            content)
    }

    @Test
    fun findOfficeBySearchTextSpecialityOnly_shouldFind1Office() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT_SPECIALITY_ONLY + "Dentist"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":2,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":2,"street":"Loewengasse","number":"5","door":"7","floor":"7","place":"Vienna","zip":1030,"city":"Vienna","country":"Austria"},"email":"dagobert@duck.example","officehours":[{"id":5,"beginTime":"09:00","endTime":"12:00","daytype":"DIENSTAG"},{"id":6,"beginTime":"14:00","endTime":"17:00","daytype":"DIENSTAG"},{"id":7,"beginTime":"09:30","endTime":"13:30","daytype":"MITTWOCH"},{"id":8,"beginTime":"08:00","endTime":"12:00","daytype":"DONNERSTAG"},{"id":9,"beginTime":"14:00","endTime":"16:00","daytype":"DONNERSTAG"},{"id":10,"beginTime":"13:00","endTime":"18:00","daytype":"FREITAG"}],"officeWorkers":[{"id":3,"uid":"test-staff-03","preTitle":"MSc","firstName":"Berta","lastName":"Hadel","posTitle":"Dr","eMail":"berta.hadel@dracu.example","specialities":[{"id":3,"specialityName":"Dentist"}],"type":"DOCTOR"},{"id":4,"uid":"test-staff-04","preTitle":"","firstName":"Mist","lastName":"Eria","posTitle":"Dipl.Ing","eMail":"mist.eria@dracu.example","specialities":[{"id":4,"specialityName":"Common Allergic"}],"type":"ASSISTANT"}]}]""",
            content)
    }

    @Test
    fun findOfficeBySearchTextSpecialityOnly_shouldFindNoResult() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT_SPECIALITY_ONLY + "Bieber"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("[]",
            content)
    }

    @Test
    fun findOfficeBySearchTextDoctorNameOnly_shouldFind1Office() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT_DOCTOR_NAME_ONLY + "Hadel"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":2,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":2,"street":"Loewengasse","number":"5","door":"7","floor":"7","place":"Vienna","zip":1030,"city":"Vienna","country":"Austria"},"email":"dagobert@duck.example","officehours":[{"id":5,"beginTime":"09:00","endTime":"12:00","daytype":"DIENSTAG"},{"id":6,"beginTime":"14:00","endTime":"17:00","daytype":"DIENSTAG"},{"id":7,"beginTime":"09:30","endTime":"13:30","daytype":"MITTWOCH"},{"id":8,"beginTime":"08:00","endTime":"12:00","daytype":"DONNERSTAG"},{"id":9,"beginTime":"14:00","endTime":"16:00","daytype":"DONNERSTAG"},{"id":10,"beginTime":"13:00","endTime":"18:00","daytype":"FREITAG"}],"officeWorkers":[{"id":3,"uid":"test-staff-03","preTitle":"MSc","firstName":"Berta","lastName":"Hadel","posTitle":"Dr","eMail":"berta.hadel@dracu.example","specialities":[{"id":3,"specialityName":"Dentist"}],"type":"DOCTOR"},{"id":4,"uid":"test-staff-04","preTitle":"","firstName":"Mist","lastName":"Eria","posTitle":"Dipl.Ing","eMail":"mist.eria@dracu.example","specialities":[{"id":4,"specialityName":"Common Allergic"}],"type":"ASSISTANT"}]}]""",
            content)
    }

    @Test
    fun findOfficeBySearchTextDoctorNameOnly_shouldFindNoResult() {
        val uri = URI_FIND_OFFICE_BY_SEARCH_TEXT_DOCTOR_NAME_ONLY + "Xerxes"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("[]",
            content)
    }

    @Test
    fun findOfficeByMedicalWorker_shouldFindOfficeByMedicalWorker() {
        val uri = URI_FIND_OFFICE_BY_MEDICAL_WORKER_ID + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]}""",
            content)
    }

    @Test
    fun findOfficeByMedicalWorker_shouldThrowResourceNotFoundExceptionWithCode404() {
        val uri = URI_FIND_OFFICE_BY_MEDICAL_WORKER_ID + 15874
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(404, mvcResult.response.status)
        assertEquals(ResourceNotFoundException::class.java,
            mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun findOfficeByMedicalWorker_shouldThrowMethodArgumentTypeMismatchException() {
        val uri = URI_FIND_OFFICE_BY_MEDICAL_WORKER_ID + "abcd"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        assertEquals(400, mvcResult.response.status)
        assertEquals(MethodArgumentTypeMismatchException::class.java,
            mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun getPatientOffices_shouldReturnAllOfficesOfPatient() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_2)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_PATIENT_OFFICES)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("""[{"id":1,"name":"Praxis Dr. Mayer","phone":"125478","fax":"02658 741258","address":{"id":1,"street":"Zieglergasse","number":"7","door":"1","floor":"7","place":"Vienna","zip":1070,"city":"Vienna","country":"Austria"},"email":"office@hugo.example","officehours":[{"id":1,"beginTime":"07:00","endTime":"12:00","daytype":"MONTAG"},{"id":2,"beginTime":"13:00","endTime":"16:00","daytype":"MONTAG"},{"id":3,"beginTime":"08:00","endTime":"11:00","daytype":"DIENSTAG"},{"id":4,"beginTime":"13:00","endTime":"18:00","daytype":"DONNERSTAG"}],"officeWorkers":[{"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example","specialities":[{"id":1,"specialityName":"Gynaekologe"}],"type":"DOCTOR"},{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"}]},{"id":2,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":2,"street":"Loewengasse","number":"5","door":"7","floor":"7","place":"Vienna","zip":1030,"city":"Vienna","country":"Austria"},"email":"dagobert@duck.example","officehours":[{"id":5,"beginTime":"09:00","endTime":"12:00","daytype":"DIENSTAG"},{"id":6,"beginTime":"14:00","endTime":"17:00","daytype":"DIENSTAG"},{"id":7,"beginTime":"09:30","endTime":"13:30","daytype":"MITTWOCH"},{"id":8,"beginTime":"08:00","endTime":"12:00","daytype":"DONNERSTAG"},{"id":9,"beginTime":"14:00","endTime":"16:00","daytype":"DONNERSTAG"},{"id":10,"beginTime":"13:00","endTime":"18:00","daytype":"FREITAG"}],"officeWorkers":[{"id":3,"uid":"test-staff-03","preTitle":"MSc","firstName":"Berta","lastName":"Hadel","posTitle":"Dr","eMail":"berta.hadel@dracu.example","specialities":[{"id":3,"specialityName":"Dentist"}],"type":"DOCTOR"},{"id":4,"uid":"test-staff-04","preTitle":"","firstName":"Mist","lastName":"Eria","posTitle":"Dipl.Ing","eMail":"mist.eria@dracu.example","specialities":[{"id":4,"specialityName":"Common Allergic"}],"type":"ASSISTANT"}]},{"id":3,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":3,"street":"Herzgasse","number":"10","door":"6","floor":"6","place":"Vienna","zip":1100,"city":"Vienna","country":"Austria"},"email":"psycho@farma.example","officehours":[{"id":11,"beginTime":"08:00","endTime":"13:00","daytype":"MONTAG"},{"id":12,"beginTime":"08:00","endTime":"13:00","daytype":"DIENSTAG"},{"id":13,"beginTime":"08:00","endTime":"13:00","daytype":"MITTWOCH"},{"id":14,"beginTime":"08:00","endTime":"13:00","daytype":"DONNERSTAG"},{"id":15,"beginTime":"08:00","endTime":"13:00","daytype":"FREITAG"}],"officeWorkers":[{"id":5,"uid":"test-staff-05","preTitle":"","firstName":"Manuel","lastName":"Meister","posTitle":"Dr.","eMail":"manuel.meister@dracu.example","specialities":[{"id":5,"specialityName":"Technician"}],"type":"DOCTOR"}]}]""", content)
    }

    @Test
    fun getPatientOffices_shouldReturnEmptyListIfPatientHasNoOffices() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_3)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_PATIENT_OFFICES)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("[]", content)
    }

    @Test
    fun getOfficeByMedicalWorkerLoggedIn() {
        given(authentication.name).willReturn(UID_FOR_MEDICALWORKER_WITH_ID_1)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        var mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_MEDICALWORKER_OFFICES)).andReturn()

        var status = mvcResult.response.status
        assertEquals(200, status)
        var content = mvcResult.response.contentAsString

        val medOffice = mapFromJson(content, OfficeDTO::class.java)

        assertNotNull(medOffice)

        mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_FIND_OFFICE_BY_ID + 1)).andReturn()

        status = mvcResult.response.status
        assertEquals(200, status)
        content = mvcResult.response.contentAsString

        val compare = mapFromJson(content, OfficeDTO::class.java)

        assertNotNull(compare)

        assertEquals(medOffice, compare)
    }

    @Test
    fun getOfficeByMedicalWorkerLoggedIn_shouldThrowUserNotAuthenticatedException() {
        given(authentication.name).willReturn("sadkljsdag")
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_MEDICALWORKER_OFFICES)).andReturn()

        assertEquals(401, mvcResult.response.status)
        assertEquals(UserNotAuthenticatedException::class.java, mvcResult.resolvedException!!.javaClass)
    }

    @Test
    fun getPatientsToLoggedInOffice() {
        given(authentication.name).willReturn(UID_FOR_MEDICALWORKER_WITH_ID_1)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_PATIENTS_OF_OFFICE)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        val patientOffice = mapFromJson(content, Array<PatientDTO>::class.java).asList()

        assertNotNull(patientOffice)
        assertTrue(patientOffice.size == 2)
        assertEquals(content, """[{"id":1,"uid":"test-patient-01","preTitle":"Dr.","firstName":"Hans","lastName":"Mueller","posTitle":"","eMail":"hans@patient.example","svnr":"1111111111"},{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"}]""")
    }
    @Test
    fun getUnconfirmedPatients_shouldThrowResourceNotFoundException() {
        logInAs("test-staff-01")
        val uri = URI_FIND_OFFICE_BY_ID + 17 + "/patients/unconfirmed"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun getUnconfirmedPatients_shouldReturnEmptyArray() {
        logInAs("test-staff-01")
        val uri = URI_FIND_OFFICE_BY_ID + 1 + "/patients/unconfirmed"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("[]", content)
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn1Patient() {
        logInAs("test-staff-05")
        val uri = URI_FIND_OFFICE_BY_ID + 3 + "/patients/unconfirmed"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":3,"uid":"test-patient-03","preTitle":"","firstName":"Maria","lastName":"Zotter","posTitle":"","eMail":"maria@patient.example","svnr":"3333111111"}]""", content)
    }

    @Test
    fun getUnconfirmedPatients_shouldReturn2Patients() {
        logInAs("test-staff-06")
        val uri = URI_FIND_OFFICE_BY_ID + 4 + "/patients/unconfirmed"
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("""[{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"},{"id":3,"uid":"test-patient-03","preTitle":"","firstName":"Maria","lastName":"Zotter","posTitle":"","eMail":"maria@patient.example","svnr":"3333111111"}]""", content)
    }
    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldReturn404DueToOffice() {
        logInAs("test-staff-01")
        val uri = URI_FIND_OFFICE_BY_ID + 37 + "/patient/" + 1
        val mvcResult = mvc.perform(MockMvcRequestBuilders.delete(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldReturn404DueToPatient() {
        logInAs("test-staff-01")
        val uri = URI_FIND_OFFICE_BY_ID + 1 + "/patient/" + 37
        val mvcResult = mvc.perform(MockMvcRequestBuilders.delete(uri)).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun deleteAppointmentsByOfficeANDPatient_shouldDeleteOneAppointment() {
        logInAs("test-staff-05")
        var uri = URI_FIND_OFFICE_BY_ID + 3 + "/patient/" + 3
        var mvcResult = mvc.perform(MockMvcRequestBuilders.delete(uri)).andReturn()

        var status = mvcResult.response.status
        assertEquals(200, status)

        uri = URI_FIND_OFFICE_BY_ID + 3 + "/patients/unconfirmed"
        mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        assertEquals("[]", content)
    }
    @Test
    fun getRegistrationCode_shouldReturnResourceNotFound() {
        given(authentication.name).willReturn("2")
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_REGISTRATIONCODE)).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun getRegistrationCode_shouldReturnNewRegistrationCode() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_1)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_REGISTRATIONCODE)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        val codeDTO = mapFromJson(content, RegistrationCodeDTO::class.java)
        assertTrue(codeDTO.code!! in 10_000_000..99_999_999)
    }

    @Test
    fun addOffice_shouldReturn404DueToOffice() {
        logInAs("test-staff-05")
        val uri = URI_FIND_OFFICE_BY_ID + 37 + "/patient/" + 3
        val mvcResult = mvc.perform(MockMvcRequestBuilders.put(uri)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content("{}")).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun addOffice_shouldReturn404DueToPatient() {
        logInAs("test-staff-05")
        val uri = URI_FIND_OFFICE_BY_ID + 3 + "/patient/" + 37
        val mvcResult = mvc.perform(MockMvcRequestBuilders.put(uri)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content("{}")).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun addOffice_shouldReturn404DueToMissingRegistrationCode() {
        logInAs("test-staff-05")
        val codeDTO = RegistrationCodeDTO()
        val inputJson = mapToJson(codeDTO)

        val uri = URI_FIND_OFFICE_BY_ID + 3 + "/patient/" + 3
        val mvcResult = mvc.perform(MockMvcRequestBuilders.put(uri)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(inputJson)).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun addOffice_shouldReturn400DueToWrongRegistrationCode() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_3)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
        var mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_REGISTRATIONCODE)).andReturn()

        var status = mvcResult.response.status
        assertEquals(200, status)

        val codeDTO = RegistrationCodeDTO()
        codeDTO.code = 1
        val inputJson = mapToJson(codeDTO)
        val uri = URI_FIND_OFFICE_BY_ID + 3 + "/patient/" + 3
        logInAs("test-staff-05")
        mvcResult = mvc.perform(MockMvcRequestBuilders.put(uri)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(inputJson)).andReturn()

        status = mvcResult.response.status
        assertEquals(400, status)
        assertEquals("Der Code ist invalid. Bitte versuchen Sie es erneut.", mvcResult.response.errorMessage)
    }

    @Test
    fun addOffice_shouldAddOnePatient() {
        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_3)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)
        var mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_REGISTRATIONCODE)).andReturn()

        var status = mvcResult.response.status
        assertEquals(200, status)
        var content = mvcResult.response.contentAsString

        val codeDTO = mapFromJson(content, RegistrationCodeDTO::class.java)
        val inputJson = mapToJson(codeDTO)

        var uri = URI_FIND_OFFICE_BY_ID + 3 + "/patient/" + 3
        logInAs("test-staff-05")
        mvcResult = mvc.perform(MockMvcRequestBuilders.put(uri)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(inputJson)).andReturn()

        status = mvcResult.response.status
        assertEquals(200, status)

        uri = URI_FIND_OFFICE_BY_ID + 3 + "/patients/unconfirmed"
        mvcResult = mvc.perform(MockMvcRequestBuilders.get(uri)).andReturn()

        status = mvcResult.response.status
        assertEquals(200, status)
        content = mvcResult.response.contentAsString

        assertEquals("[]", content)

        given(authentication.name).willReturn(UID_FOR_PATIENT_WITH_ID_3)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_GET_PATIENT_OFFICES)).andReturn()

        status = mvcResult.response.status
        assertEquals(200, status)
        content = mvcResult.response.contentAsString
        assertEquals("""[{"id":3,"name":"Praxis Dr. Hubert","phone":"125478","fax":"02658 741258","address":{"id":3,"street":"Herzgasse","number":"10","door":"6","floor":"6","place":"Vienna","zip":1100,"city":"Vienna","country":"Austria"},"email":"psycho@farma.example","officehours":[{"id":11,"beginTime":"08:00","endTime":"13:00","daytype":"MONTAG"},{"id":12,"beginTime":"08:00","endTime":"13:00","daytype":"DIENSTAG"},{"id":13,"beginTime":"08:00","endTime":"13:00","daytype":"MITTWOCH"},{"id":14,"beginTime":"08:00","endTime":"13:00","daytype":"DONNERSTAG"},{"id":15,"beginTime":"08:00","endTime":"13:00","daytype":"FREITAG"}],"officeWorkers":[{"id":5,"uid":"test-staff-05","preTitle":"","firstName":"Manuel","lastName":"Meister","posTitle":"Dr.","eMail":"manuel.meister@dracu.example","specialities":[{"id":5,"specialityName":"Technician"}],"type":"DOCTOR"}]}]""", content)
    }
}
