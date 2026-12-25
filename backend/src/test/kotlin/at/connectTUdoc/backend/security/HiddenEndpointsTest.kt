package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.BackendApplication
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpHeaders.AUTHORIZATION
import org.springframework.http.HttpMethod
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

/**
 * SEC-04: only our own controllers give access to data. Spring Data REST must not offer the tables directly.
 */
@SpringBootTest(classes = [BackendApplication::class])
class HiddenEndpointsTest {

    @Autowired
    private lateinit var context: WebApplicationContext

    private lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply<DefaultMockMvcBuilder>(springSecurity()).build()
    }

    @Test
    fun tablesAreNotReadable() {
        for (table in listOf("appointments", "chatMessages", "chatThreads", "medicalWorkers", "medicines", "offices", "patients")) {
            assertNotFound(HttpMethod.GET, "/" + table)
            assertNotFound(HttpMethod.GET, "/" + table + "/1")
        }
        assertNotFound(HttpMethod.GET, "/")
        assertNotFound(HttpMethod.GET, "/profile")
    }

    @Test
    fun rowsCannotBeDeleted() {
        assertNotFound(HttpMethod.DELETE, "/chatMessages/1")
    }

    private fun assertNotFound(method: HttpMethod, path: String) {
        val status = mvc.perform(request(method, "https://localhost" + path).header(AUTHORIZATION, "Bearer " + TestAuthority.token("test-patient-01")))
            .andReturn().response.status
        assertEquals(404, status, "$method $path")
    }

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun useTestAuthority(settings: DynamicPropertyRegistry) = TestAuthority.register(settings)
    }
}
