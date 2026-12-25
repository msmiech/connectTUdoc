package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.security.TestAuthority
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpHeaders.AUTHORIZATION
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext

/**
 * QR-05: the demo has no Firebase project, so nobody gets notifications. Everything else has to work.
 */
@SpringBootTest(classes = [BackendApplication::class])
@Transactional
class WithoutFirebaseTest {

    @Autowired
    private lateinit var context: WebApplicationContext
    private lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply<DefaultMockMvcBuilder>(springSecurity()).build()
    }

    @Test
    fun messagesCanBeSent() {
        mvc.perform(postAs("test-patient-01", "/chat/message/1", "Hello"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Hello"))
    }

    @Test
    fun devicesCanBeRegistered() {
        mvc.perform(postAs("test-patient-01", "/patient/subscribe", "device")).andExpect(status().isOk())
    }

    private fun postAs(user: String, path: String, body: String) = post("https://localhost$path")
        .header(AUTHORIZATION, "Bearer " + TestAuthority.token(user)).contentType(MediaType.APPLICATION_JSON).content(body)

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun useTestAuthority(settings: DynamicPropertyRegistry) = TestAuthority.register(settings)
    }
}
