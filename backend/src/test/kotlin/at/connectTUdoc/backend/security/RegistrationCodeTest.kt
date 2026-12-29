package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.office.application.RegistrationCodeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.concurrent.Executors

// In the test data, patient 3 is not registered at office 3 yet
private const val PATIENT = "test-patient-03"
private const val STAFF = "test-staff-05"

/** FR-04, SEC-06: a code registers a patient, and nobody can do that by guessing it. */
class RegistrationCodeTest : AbstractAccessTest() {

    @Autowired
    private lateinit var codes: RegistrationCodeRepository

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

    @Test
    fun code_expires() {
        val code = newCode()
        codes.findById(3).get().expires = Instant.now().minusSeconds(1)

        assertEquals(400, register(code))
    }

    /** Runs without the transaction of the test, so that each request has its own. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DirtiesContext
    fun parallelAttempts_areCountedToo() {
        val code = newCode()

        val answers = Executors.newFixedThreadPool(8).use { threads ->
            (1..20).map { threads.submit<String?> { registerWith(code - 1).errorMessage } }.map { it.get() }
        }

        assertEquals(5, answers.count { it!!.startsWith("Der Code ist invalid") })
        assertEquals(15, answers.count { it!!.startsWith("Zu viele") })
        assertEquals(400, register(code))
    }

    private fun newCode(): Int = Regex("""\{"code":(\d+)}""")
        .matchEntire(call(PATIENT, get("$HOST/office/patient/registrationcode")).contentAsString)!!.groupValues[1].toInt()

    private fun register(code: Int): Int = registerWith(code).status

    private fun registerWith(code: Int) =
        call(STAFF, put("$HOST/office/3/patient/3").contentType(MediaType.APPLICATION_JSON).content("""{"code":$code}"""))
}
