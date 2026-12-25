package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.appointment.application.AppointmentRepository
import at.connectTUdoc.backend.office.application.MedicalWorkerRepository
import at.connectTUdoc.backend.office.application.OfficeRepository
import at.connectTUdoc.backend.office.domain.MedWorkerType
import at.connectTUdoc.backend.office.domain.Office
import at.connectTUdoc.backend.patient.application.PatientRepository
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put

// In the test data, these two people work at office 2, and patients 1 and 2 are registered there
private const val OFFICE = 2L
private const val DOCTOR = "test-staff-03"
private const val ASSISTANT = "test-staff-04"

private const val PATIENT = "test-patient-01"
private const val DOCTOR_ELSEWHERE = "test-staff-01"
private const val UNKNOWN_USER = "unknown"

private val staff = listOf(DOCTOR, ASSISTANT)
private val outsiders = listOf(PATIENT, DOCTOR_ELSEWHERE, UNKNOWN_USER)

private const val DOCTOR_JSON = """{"uid":"$DOCTOR","firstName":"Berta","lastName":"Hadel","type":"DOCTOR"}"""

/** SEC-04, SEC-05: what doctors, assistants and everyone else can do with an office. */
class OfficeAccessTest : AbstractAccessTest() {

    @Autowired
    private lateinit var offices: OfficeRepository

    @Autowired
    private lateinit var workers: MedicalWorkerRepository

    @Autowired
    private lateinit var patients: PatientRepository

    @Autowired
    private lateinit var appointments: AppointmentRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Test
    fun office_canOnlyBeChangedByItsDoctors() {
        assertHidden(outsiders, OFFICE) { change("""{"id":$it,"name":"New"}""") }
        assertEquals(403, call(ASSISTANT, change("""{"id":$OFFICE,"name":"New"}""")).status)
        assertEquals("Praxis Dr. Hubert", office(OFFICE).name)

        assertAllowed(listOf(DOCTOR), OFFICE) { change("""{"id":$it,"name":"New"}""") }
        assertEquals("New", office(OFFICE).name)
    }

    @Test
    fun office_canOnlyBeDeletedByItsDoctors() {
        assertHidden(outsiders, OFFICE) { delete("$HOST/office/$it") }
        assertEquals(403, call(ASSISTANT, delete("$HOST/office/$OFFICE")).status)

        assertAllowed(listOf(DOCTOR), OFFICE) { delete("$HOST/office/$it") }
        entityManager.flush()
        assertFalse(offices.existsById(OFFICE))
        assertEquals(3, patients.count(), "The patients are still there")
    }

    @Test
    fun waitingPatients_areOnlyVisibleForStaff() {
        assertHidden(outsiders, OFFICE) { get("$HOST/office/$it/patients/unconfirmed") }
        assertAllowed(staff, OFFICE) { get("$HOST/office/$it/patients/unconfirmed") }
    }

    @Test
    fun patients_canOnlyBeDeclinedByStaff() {
        val before = appointments.count()
        assertHidden(outsiders, OFFICE) { delete("$HOST/office/$it/patient/1") }
        assertEquals(before, appointments.count())

        assertAllowed(staff, OFFICE) { delete("$HOST/office/$it/patient/1") }
        assertEquals(before - 1, appointments.count())
    }

    @Test
    fun patients_canOnlyBeRegisteredByStaff() {
        val code = call("test-patient-03", get("$HOST/office/patient/registrationcode")).contentAsString
        val register = { office: Long -> put("$HOST/office/$office/patient/3").json(code) }

        assertHidden(outsiders + "test-patient-03", OFFICE, register)
        assertAllowed(listOf(ASSISTANT), OFFICE, register)
    }

    @Test
    fun newOffice_belongsToTheUserWhoCreatesIt() {
        val created = create(UNKNOWN_USER, """{"name":"Mine"}""")

        assertEquals(200, created.status)
        val office = offices.findAll().single { it.name == "Mine" }
        assertEquals(listOf(UNKNOWN_USER to MedWorkerType.DOCTOR), office.officeWorkers!!.map { it.uid to it.type })
    }

    @Test
    fun newOffice_cannotReplaceAnExistingOne() {
        assertEquals(200, create(UNKNOWN_USER, """{"id":$OFFICE,"name":"Mine","address":{"id":2,"street":"Mine"}}""").status)

        assertEquals("Praxis Dr. Hubert", office(OFFICE).name)
        assertEquals("Loewengasse", office(OFFICE).address!!.street)
    }

    @Test
    fun newOffice_cannotTakeStaffFromAnother() {
        assertEquals(409, create(UNKNOWN_USER, """{"name":"Mine","officeWorkers":[$DOCTOR_JSON]}""").status)
        create(UNKNOWN_USER, """{"name":"Mine","officeWorkers":[{"id":3,"uid":"$UNKNOWN_USER","type":"DOCTOR"}]}""")

        assertEquals(DOCTOR, workers.findById(3).get().uid)
        assertEquals(staff, office(OFFICE).officeWorkers!!.map { it.uid })
    }

    @Test
    fun doctor_managesTheStaff() {
        val changed = call(DOCTOR, change("""{"id":$OFFICE,"officeWorkers":[$DOCTOR_JSON,{"uid":"new","lastName":"New","type":"ASSISTANT"}]}"""))

        assertEquals(200, changed.status)
        assertEquals(listOf(DOCTOR, "new"), office(OFFICE).officeWorkers!!.map { it.uid })
        assertEquals(404, call(ASSISTANT, get("$HOST/office/$OFFICE/patients/unconfirmed")).status, "Has left the office")
        assertEquals(200, call("new", get("$HOST/office/$OFFICE/patients/unconfirmed")).status)
    }

    @Test
    fun doctor_cannotChangeStaffOfAnotherOffice() {
        val takeOver = """{"id":$OFFICE,"officeWorkers":[$DOCTOR_JSON,{"id":1,"uid":"mine","type":"DOCTOR"}]}"""
        val lure = """{"id":$OFFICE,"officeWorkers":[$DOCTOR_JSON,{"uid":"$DOCTOR_ELSEWHERE","type":"ASSISTANT"}]}"""

        call(DOCTOR, change(takeOver))
        assertEquals(409, call(DOCTOR, change(lure)).status)

        assertEquals(DOCTOR_ELSEWHERE, workers.findById(1).get().uid)
        assertEquals(MedWorkerType.DOCTOR, workers.findById(1).get().type)
    }

    @Test
    fun office_keepsAtLeastOneDoctor() {
        assertEquals(400, call(DOCTOR, change("""{"id":$OFFICE,"officeWorkers":[]}""")).status)
        assertEquals(400, call(DOCTOR, change("""{"id":$OFFICE,"officeWorkers":[{"uid":"$DOCTOR","type":"ASSISTANT"}]}""")).status)
    }

    @Test
    fun change_leavesPatientsAndOtherOfficesAlone() {
        val body = """{"id":$OFFICE,"address":{"id":1,"street":"New"},"officehours":[{"id":1,"daytype":"MONTAG","beginTime":"01:00","endTime":"02:00"}]}"""

        assertEquals(200, call(DOCTOR, change(body)).status)

        assertEquals("New", office(OFFICE).address!!.street)
        assertEquals("Zieglergasse", office(1).address!!.street)
        assertEquals(4, office(1).getOfficehours()!!.size)
        assertEquals(2, office(OFFICE).officePatients!!.size, "The patients are still registered")
    }

    /** Reads the office from the database, not from memory. */
    private fun office(id: Long): Office {
        entityManager.flush()
        entityManager.clear()
        return offices.findById(id).get()
    }

    private fun create(user: String, body: String): MockHttpServletResponse = call(user, post("$HOST/office").json(body))

    private fun change(body: String) = put("$HOST/office").json(body)

    private fun MockHttpServletRequestBuilder.json(body: String) = contentType(MediaType.APPLICATION_JSON).content(body)
}
