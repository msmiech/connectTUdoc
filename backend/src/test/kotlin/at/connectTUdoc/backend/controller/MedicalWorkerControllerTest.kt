package at.connectTUdoc.backend.controller

import at.connectTUdoc.backend.controller.abstracts.AbstractWebTest
import at.connectTUdoc.backend.dto.MedicalWorkerDTO
import at.connectTUdoc.backend.utils.TestUtilsMedConnect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders

private const val URI_CREATE_MEDICAL_WORKER = "/medicalworker"
private const val URI_FIND_ALL_MEDICAL_WORKERS = "/medicalworker"

/**
 * This abstract class contains the medical worker controller web testing cases
 */
class MedicalWorkerControllerTest : AbstractWebTest() {

    @Test
    @Disabled("Endpoint does not exist, see issue #16")
    fun createMedicalWorker_NewMedicalWorkerInDatabase() {
        val medicalWorker = TestUtilsMedConnect.getSingleMedicalWorkerDTO()

        val inputJson = mapToJson(medicalWorker)
        val mvcResult = mvc.perform(MockMvcRequestBuilders.post(URI_CREATE_MEDICAL_WORKER)
            .contentType(MediaType.APPLICATION_JSON_VALUE).content(inputJson)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString

        // Validate the correct
        val resp = mapFromJson(content, MedicalWorkerDTO::class.java)
        // innsert ID´s
        medicalWorker.id = resp.id
        medicalWorker.specialities!!.zip(resp.specialities!!).forEach { (expected, saved) -> expected.id = saved.id }

        assertEquals(resp, medicalWorker)
    }

    @Test
    @Disabled("Endpoint does not exist, see issue #16")
    fun findAllMedicalWorker_Find6MedicalWorkers() {
        val mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_FIND_ALL_MEDICAL_WORKERS)).andReturn()

        val status = mvcResult.response.status
        assertEquals(200, status)
        val content = mvcResult.response.contentAsString
        assertEquals("[{" +
            """"id":1,"uid":"test-staff-01","preTitle":"ire","firstName":"Marcus","lastName":"Mayer","posTitle":"Vamp","eMail":"graf@dracu.example""""+
            ""","specialities":[{"id":1,"specialityName":"Gynäkologe"}],"type":"DOCTOR"},"""+
            """{"id":2,"uid":"test-staff-02","preTitle":"tent","firstName":"Max","lastName":"Muster","posTitle":"Ass","eMail":"max.muster@dracu.example""""+
            ""","specialities":[{"id":2,"specialityName":"Technician"}],"type":"ASSISTANT"},"""+
            """{"id":3,"uid":"test-staff-03","preTitle":"MSc","firstName":"Berta","lastName":"Hadel","posTitle":"Dr","eMail":"berta.hadel@dracu.example""""+
            ""","specialities":[{"id":3,"specialityName":"Dentist"}],"type":"DOCTOR"},"""+
            """{"id":4,"uid":"test-staff-04","preTitle":"","firstName":"Mist","lastName":"Eria","posTitle":"Dipl.Ing","eMail":"mist.eria@dracu.example""""+
            ""","specialities":[{"id":4,"specialityName":"Common Allergic"}],"type":"ASSISTANT"},"""+
            """{"id":5,"uid":"test-staff-05","preTitle":"","firstName":"Manuel","lastName":"Meister","posTitle":"Dr.","eMail":"manuel.meister@dracu.example"""" +
            ""","specialities":[{"id":5,"specialityName":"Technician"}],"type":"DOCTOR"},"""+
            """{"id":6,"uid":"test-staff-06","preTitle":"","firstName":"Eva","lastName":"Jung","posTitle":"Dr.","eMail":"eva.jung@dracu.example""""+
            ""","specialities":[{"id":6,"specialityName":"Psychology"}],"type":"DOCTOR"}]""", content)
    }
}
