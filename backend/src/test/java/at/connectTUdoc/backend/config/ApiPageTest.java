package at.connectTUdoc.backend.config;

import at.connectTUdoc.backend.BackendApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The API page is public and describes our controllers.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc
public class ApiPageTest {

    @Autowired
    private MockMvc mvc;

    @Test
    public void description_listsOurEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs").secure(true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("MedicalConnect"))
                .andExpect(jsonPath("$.paths['/office/{id}'].get.summary").isNotEmpty());
    }

    @Test
    public void page_opensWithoutToken() throws Exception {
        mvc.perform(get("/swagger-ui.html").secure(true))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/swagger-ui/index.html"));
        mvc.perform(get("/swagger-ui/index.html").secure(true)).andExpect(status().isOk());
    }
}
