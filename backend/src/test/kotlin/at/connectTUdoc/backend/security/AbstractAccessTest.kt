package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.common.application.NotificationService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpHeaders.AUTHORIZATION
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext

internal const val HOST = "https://localhost"
private const val MISSING = 9999L

/**
 * Sends requests as different users through the real security filter chain.
 * Only the external authority and the notifications of Firebase are replaced.
 */
@SpringBootTest(classes = [BackendApplication::class])
@Transactional
abstract class AbstractAccessTest {

    @Autowired
    private lateinit var context: WebApplicationContext

    @MockitoBean
    private lateinit var firebase: NotificationService
    private lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply<DefaultMockMvcBuilder>(springSecurity()).build()
    }

    /** @param user null for a request without login */
    protected fun call(user: String?, request: AbstractMockHttpServletRequestBuilder<*>): MockHttpServletResponse {
        user?.let { request.header(AUTHORIZATION, "Bearer " + TestAuthority.token(it)) }
        return mvc.perform(request).andReturn().response
    }

    /** @param request creates the request for the record with this ID */
    protected fun assertAllowed(users: List<String>, id: Long, request: (Long) -> AbstractMockHttpServletRequestBuilder<*>) = assertAll(
        users.map { user -> { assertEquals(200, call(user, request(id)).status, "$user has access") } }
    )

    /** These users get the same answer as for a record that does not exist, so they do not learn what exists. */
    protected fun assertHidden(users: List<String>, id: Long, request: (Long) -> AbstractMockHttpServletRequestBuilder<*>) = assertAll(
        users.map { user ->
            {
                val refused = call(user, request(id))
                assertEquals(404, refused.status, "$user has no access")
                val notFound = call(user, request(MISSING))
                assertEquals(notFound.status to notFound.errorMessage, refused.status to refused.errorMessage, "$user learns that it exists")
                assertEquals("", refused.contentAsString)
            }
        }
    )

    companion object {
        @DynamicPropertySource
        @JvmStatic
        fun useTestAuthority(settings: DynamicPropertyRegistry) = TestAuthority.register(settings)
    }
}
