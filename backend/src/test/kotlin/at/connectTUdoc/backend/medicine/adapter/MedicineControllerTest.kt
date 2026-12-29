package at.connectTUdoc.backend.medicine.adapter

import at.connectTUdoc.backend.common.application.NotificationService
import at.connectTUdoc.backend.utils.AbstractWebTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContext
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders

private const val URI_MEDICINE = "/medicine"

/**
 * FR-08: a medicine can be looked up by its ID.
 */
class MedicineControllerTest : AbstractWebTest() {

    @MockitoBean
    private lateinit var authentication: Authentication

    @MockitoBean
    private lateinit var securityContext: SecurityContext

    @MockitoBean
    private lateinit var notificationService: NotificationService

    @Test
    fun findMedicineById_ThrowsResourceNotFoundException() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_MEDICINE + "/0001371")).andReturn()

        val status = mvcResult.response.status
        assertEquals(404, status)
    }

    @Test
    fun findMedicineById_ReturnsOneMedicine() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_MEDICINE + "/0001370")).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("""{"id":"0001370","name":"Aknichthol Lotion"}""", content)
    }
}
