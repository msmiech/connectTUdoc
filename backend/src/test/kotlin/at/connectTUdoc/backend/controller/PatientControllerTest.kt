package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.controller.abstracts.AbstractWebTest
import at.connectTUdoc.backend.service.FirebaseService
import com.google.firebase.auth.UserRecord
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContext
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders

private const val URI_USER_AUTH = "/patient/current"
private const val NEW_FIREBASE_USER_UID = "newuid12345"
private const val NEW_FIREBASE_USER_MAIL = "hans@huber.example"
private const val NEW_FIREBASE_USER_NAME = "Herbert Huber"
private const val KNOWN_FIREBASE_USER_UID = "test-patient-02"
private const val KNOWN_FIREBASE_USER_MAIL = "franz@patient.example"
private const val KNOWN_FIREBASE_USER_NAME = "Franz Walder"

/**
 * This abstract class contains the patient controller web testing cases
 */
class PatientControllerTest : AbstractWebTest() {

    @MockitoBean
    private lateinit var firebaseService: FirebaseService

    @MockitoBean
    private lateinit var userRecord: UserRecord

    @MockitoBean
    private lateinit var authentication: Authentication

    @MockitoBean
    private lateinit var securityContext: SecurityContext

    @Test
    fun userAuth_shouldCreateNewMedconnectUserIfNotAlreadyPresent() {
        given(userRecord.email).willReturn(NEW_FIREBASE_USER_MAIL)
        given(userRecord.displayName).willReturn(NEW_FIREBASE_USER_NAME)
        given(firebaseService.getUserByUid(NEW_FIREBASE_USER_UID)).willReturn(userRecord)
        given(authentication.name).willReturn(NEW_FIREBASE_USER_UID)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_USER_AUTH)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)

        val content = mvcResult.response.contentAsString
        assertEquals("""{"id":4,"uid":"newuid12345","preTitle":"","firstName":"Herbert","lastName":"Huber","posTitle":"","eMail":"hans@huber.example","svnr":""}""", content)
    }

    @Test
    fun userAuth_shouldReturnUserIfAlreadyPresent() {
        given(userRecord.email).willReturn(KNOWN_FIREBASE_USER_MAIL)
        given(userRecord.displayName).willReturn(KNOWN_FIREBASE_USER_NAME)
        given(firebaseService.getUserByUid(KNOWN_FIREBASE_USER_UID)).willReturn(userRecord)
        given(authentication.name).willReturn(KNOWN_FIREBASE_USER_UID)
        given(securityContext.authentication).willReturn(authentication)
        SecurityContextHolder.setContext(securityContext)

        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_USER_AUTH)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)

        val content = mvcResult.response.contentAsString
        assertEquals("""{"id":2,"uid":"test-patient-02","preTitle":"","firstName":"Franz","lastName":"Walder","posTitle":"Bsc.","eMail":"franz@patient.example","svnr":"2222111111"}""", content)
    }
}
