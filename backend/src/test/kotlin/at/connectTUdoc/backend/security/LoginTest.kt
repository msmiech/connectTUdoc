package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.exception.UserNotAuthenticatedException
import at.connectTUdoc.backend.service.FirebaseService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.BDDMockito.given
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

private const val TOKEN_HEADER = "X-Firebase-Auth"
private const val STAFF_UID = "test-staff-01" // office worker in the test data
private const val PROTECTED = "/medicalworker/fire"
private const val PUBLIC = "/office/1"

/**
 * SEC-01, SEC-08: requests go through the real security filter chain. Only Firebase itself is replaced.
 * The tests describe the login as it was in 2019, so that an upgrade cannot change it unnoticed.
 */
@SpringBootTest(classes = [BackendApplication::class])
class LoginTest {

    @Autowired
    private lateinit var context: WebApplicationContext

    @MockitoBean
    private lateinit var firebase: FirebaseService
    private lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply<DefaultMockMvcBuilder>(springSecurity()).build()
        given(firebase.getUserIdFromIdToken("accepted")).willReturn(STAFF_UID)
        given(firebase.getUserIdFromIdToken("rejected")).willThrow(UserNotAuthenticatedException("rejected"))
    }

    private fun https(path: String): MockHttpServletRequestBuilder = get("https://localhost$path")

    @Test
    fun protectedPage_withoutToken_isRefused() {
        mvc.perform(https(PROTECTED)).andExpect(status().isForbidden())
    }

    @Test
    fun protectedPage_withEmptyToken_isRefused() {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "")).andExpect(status().isForbidden())
    }

    @Test
    fun protectedPage_withRejectedToken_isRefused() {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "rejected")).andExpect(status().isForbidden())
    }

    @Test
    fun protectedPage_withAcceptedToken_runsAsThatUser() {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "accepted"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uid").value(STAFF_UID))
    }

    @Test
    fun login_isNotRememberedForTheNextRequest() {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "accepted")).andExpect(status().isOk())
        mvc.perform(https(PROTECTED)).andExpect(status().isForbidden())
    }

    @Test
    fun publicPages_needNoToken() {
        for (path in listOf("/office", PUBLIC, "/office/searchText/Mayer", "/office/searchTextNameOnly/Mayer",
            "/office/searchTextSpecialityNameOnly/Dentist", "/office/searchTextDoctorNameOnly/Mayer",
            "/appointment/available/1/10-12-2018")) {
            mvc.perform(https(path)).andExpect(status().isOk())
        }
        verify(firebase, never()).getUserIdFromIdToken(anyString())
    }

    @Test
    fun publicPage_withRejectedToken_isRefused() {
        mvc.perform(https(PUBLIC).header(TOKEN_HEADER, "rejected")).andExpect(status().isForbidden())
    }

    @Test
    fun plainHttp_isRedirectedToHttps() {
        mvc.perform(get(PUBLIC)).andExpect(status().isFound()).andExpect(redirectedUrl("https://localhost" + PUBLIC))
    }
}
