package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.config.security.WebSecurityConfig
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jwt.PlainJWT
import com.nimbusds.jwt.SignedJWT
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpHeaders.AUTHORIZATION
import org.springframework.http.HttpHeaders.WWW_AUTHENTICATE
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext

private const val STAFF_UID = "test-staff-01" // office worker in the test data
private const val PROTECTED = "/medicalworker/fire"
private const val PUBLIC = "/office/1"

/**
 * SEC-01, SEC-08: requests go through the real security filter chain with really signed tokens.
 */
@SpringBootTest(classes = [BackendApplication::class])
@Transactional
class LoginTest {

    @Autowired
    private lateinit var context: WebApplicationContext
    private lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply<DefaultMockMvcBuilder>(springSecurity()).build()
    }

    private fun https(path: String, token: String? = null): MockHttpServletRequestBuilder =
        get("https://localhost$path").apply { token?.let { header(AUTHORIZATION, "Bearer $it") } }

    private fun assertRefused(token: String?) {
        mvc.perform(https(PROTECTED, token))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string(WWW_AUTHENTICATE, startsWith("Bearer")))
    }

    @Test
    fun validToken_runsAsThatUser() {
        mvc.perform(https(PROTECTED, TestAuthority.token(STAFF_UID)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uid").value(STAFF_UID))
    }

    @Test
    fun missingToken_isRefused() = assertRefused(null)

    @Test
    fun emptyToken_isRefused() = assertRefused("")

    @Test
    fun textThatIsNoToken_isRefused() = assertRefused("accepted")

    @Test
    fun expiredToken_isRefused() =
        assertRefused(TestAuthority.token(STAFF_UID) { expirationTime(TestAuthority.minutesFromNow(-2)) })

    @Test
    fun tokenThatNeverExpires_isRefused() = assertRefused(TestAuthority.token(STAFF_UID) { expirationTime(null) })

    @Test
    fun tokenForLater_isRefused() =
        assertRefused(TestAuthority.token(STAFF_UID) { notBeforeTime(TestAuthority.minutesFromNow(2)) })

    @Test
    fun tokenOfAnotherIssuer_isRefused() =
        assertRefused(TestAuthority.token(STAFF_UID) { issuer("https://other.example.org") })

    @Test
    fun tokenForAnotherApplication_isRefused() {
        assertRefused(TestAuthority.token(STAFF_UID) { audience("another-application") })
        assertRefused(TestAuthority.token(STAFF_UID) { audience(null as String?) })
    }

    @Test
    fun tokenWithoutUser_isRefused() {
        assertRefused(TestAuthority.token(null))
        assertRefused(TestAuthority.token(""))
    }

    @Test
    fun tokenSignedWithAnotherKey_isRefused() =
        assertRefused(TestAuthority.token(STAFF_UID, signedWith = TestAuthority.newKey()))

    @Test
    fun changedToken_isRefused() {
        val (header, _, signature) = TestAuthority.token("test-patient-01").split(".")
        val otherUser = TestAuthority.token(STAFF_UID).split(".")[1]

        assertRefused("$header.$otherUser.$signature")
    }

    @Test
    fun unsignedToken_isRefused() = assertRefused(PlainJWT(TestAuthority.claims(STAFF_UID)).serialize())

    @Test
    fun tokenSignedWithAPassword_isRefused() {
        val token = SignedJWT(JWSHeader(JWSAlgorithm.HS256), TestAuthority.claims(STAFF_UID))
        token.sign(MACSigner("a password that is long enough for HS256"))

        assertRefused(token.serialize())
    }

    /** Otherwise Spring would accept tokens for any application. */
    @Test
    fun emptyAudienceSetting_isRefused() {
        assertThrows<IllegalArgumentException> { WebSecurityConfig().additionalTokenChecks("") }
    }

    @Test
    fun login_isNotRememberedForTheNextRequest() {
        mvc.perform(https(PROTECTED, TestAuthority.token(STAFF_UID))).andExpect(status().isOk())
        assertRefused(null)
    }

    @Test
    fun publicPages_needNoToken() {
        for (path in listOf("/office", PUBLIC, "/office/searchText/Mayer", "/office/searchTextNameOnly/Mayer",
            "/office/searchTextSpecialityNameOnly/Dentist", "/office/searchTextDoctorNameOnly/Mayer",
            "/appointment/available/1/10-12-2018")) {
            mvc.perform(https(path)).andExpect(status().isOk())
        }
    }

    @Test
    fun publicPage_withInvalidToken_isRefused() {
        mvc.perform(https(PUBLIC, "invalid")).andExpect(status().isUnauthorized())
    }

    @Test
    fun plainHttp_isRedirectedToHttps() {
        mvc.perform(get(PUBLIC)).andExpect(status().isFound()).andExpect(redirectedUrl("https://localhost" + PUBLIC))
    }

    @Test
    fun firstVisit_takesNameAndEmailFromTheToken() {
        val token = TestAuthority.token("new-user") { claim("name", "Erika Anna Huber").claim("email", "erika@example.org") }

        mvc.perform(https("/patient/current", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uid").value("new-user"))
            .andExpect(jsonPath("$.firstName").value("Erika"))
            .andExpect(jsonPath("$.lastName").value("Anna Huber"))
            .andExpect(jsonPath("$.eMail").value("erika@example.org"))
    }

    @Test
    fun firstVisit_worksWithoutNameAndEmail() {
        mvc.perform(https("/patient/current", TestAuthority.token("new-user")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.uid").value("new-user"))
            .andExpect(jsonPath("$.firstName").value(""))
    }

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun useTestAuthority(settings: DynamicPropertyRegistry) = TestAuthority.register(settings)
    }
}
