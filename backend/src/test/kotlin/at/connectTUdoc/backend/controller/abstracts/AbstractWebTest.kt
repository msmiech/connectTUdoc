package at.connectTUdoc.backend.controller.abstracts

import at.connectTUdoc.backend.BackendApplication
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.web.WebAppConfiguration
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext
import tools.jackson.databind.ObjectMapper

/**
 * This abstract class contains the common used variables and methods for controller web testing
 */
@SpringBootTest(classes = [BackendApplication::class])
@WebAppConfiguration
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@Transactional
abstract class AbstractWebTest {

    @Autowired
    protected lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    protected lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()
    }

    protected fun logInAs(uid: String, name: String? = null, email: String? = null) {
        val token = Jwt.withTokenValue("not checked here").header("alg", "none").subject(uid)
        name?.let { token.claim("name", it) }
        email?.let { token.claim("email", it) }
        SecurityContextHolder.setContext(SecurityContextImpl(JwtAuthenticationToken(token.build(), emptyList())))
    }

    protected fun mapToJson(obj: Any): String = objectMapper.writeValueAsString(obj)

    protected fun <T : Any> mapFromJson(json: String, type: Class<T>): T = objectMapper.readValue(json, type)
}
