package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.BackendApplication
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * The API page is public and describes our controllers.
 */
@SpringBootTest(classes = [BackendApplication::class])
@AutoConfigureMockMvc
class ApiPageTest {

    @Autowired
    private lateinit var mvc: MockMvc

    @Test
    fun description_listsOurEndpoints() {
        mvc.perform(get("/v3/api-docs").secure(true))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("MedicalConnect"))
            .andExpect(jsonPath("$.paths['/office/{id}'].get.summary").isNotEmpty())
            .andExpect(jsonPath("$.components.securitySchemes.login.scheme").value("bearer"))
    }

    @Test
    fun page_opensWithoutToken() {
        mvc.perform(get("/swagger-ui.html").secure(true))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/swagger-ui/index.html"))
        mvc.perform(get("/swagger-ui/index.html").secure(true)).andExpect(status().isOk())
    }
}
