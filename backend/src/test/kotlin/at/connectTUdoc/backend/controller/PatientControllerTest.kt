package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.controller.abstracts.AbstractWebTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders

private const val URI_USER_AUTH = "/patient/current"
private const val NEW_USER_UID = "newuid12345"
private const val NEW_USER_MAIL = "hans@huber.example"
private const val NEW_USER_NAME = "Herbert Huber"
private const val KNOWN_USER_UID = "test-patient-02"
private const val KNOWN_USER_MAIL = "franz@patient.example"
private const val KNOWN_USER_NAME = "Franz Walder"

/**
 * This abstract class contains the patient controller web testing cases
 */
class PatientControllerTest : AbstractWebTest() {

    @Test
    fun userAuth_shouldCreateNewMedconnectUserIfNotAlreadyPresent() {
        logInAs(NEW_USER_UID, NEW_USER_NAME, NEW_USER_MAIL)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_USER_AUTH)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)

        val content = mvcResult.response.contentAsString
        assertEquals("""{"id":4,"uid":"newuid12345","preTitle":"","firstName":"Herbert","lastName":"Huber","posTitle":"","eMail":"hans@huber.example","svnr":""}""", content)
    }

    @Test
    fun userAuth_shouldReturnUserIfAlreadyPresent() {
        logInAs(KNOWN_USER_UID, KNOWN_USER_NAME, KNOWN_USER_MAIL)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_USER_AUTH)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)

        val content = mvcResult.response.contentAsString
        assertEquals("""{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"}""", content)
    }
}
