package at.connectTUdoc.backend.security

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put

// In the test data, patient 3 is not registered at office 3 yet
private const val PATIENT = "test-patient-03"
private const val STAFF = "test-staff-05"

/** SEC-06: nobody can register a patient by guessing the code. */
class RegistrationCodeTest : AbstractAccessTest() {

    @Test
    fun code_hasEightDigits() {
        repeat(20) { assertEquals(8, newCode().toString().length) }
    }

    @Test
    fun code_worksOnce() {
        val code = newCode()

        assertEquals(200, register(code))
        assertEquals(404, register(code))
    }

    @Test
    fun code_isReplacedByANewOne() {
        val old = newCode()
        val new = newCode()

        assertTrue(old != new)
        assertEquals(400, register(old))
        assertEquals(200, register(new))
    }

    @Test
    fun code_isBlockedAfterFiveWrongAttempts() {
        val code = newCode()
        repeat(5) { assertEquals(400, register(code - 1)) }

        assertEquals(400, register(code), "The right code comes too late")
        assertEquals(200, register(newCode()), "A new code works")
    }

    @Test
    fun fourWrongAttempts_areForgiven() {
        val code = newCode()
        repeat(4) { register(code - 1) }

        assertEquals(200, register(code))
    }

    private fun newCode(): Int = Regex("""\{"code":(\d+)}""")
        .matchEntire(call(PATIENT, get("$HOST/office/patient/registrationcode")).contentAsString)!!.groupValues[1].toInt()

    private fun register(code: Int): Int =
        call(STAFF, put("$HOST/office/3/patient/3").contentType(MediaType.APPLICATION_JSON).content("""{"code":$code}""")).status
}
