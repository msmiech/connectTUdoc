package at.connectTUdoc.backend.security;

import at.connectTUdoc.backend.BackendApplication;
import at.connectTUdoc.backend.service.FirebaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/**
 * SEC-04: only our own controllers give access to data. Spring Data REST must not offer the tables directly.
 */
@SpringBootTest(classes = BackendApplication.class)
public class HiddenEndpointsTest {

    @Autowired
    private WebApplicationContext context;
    @MockitoBean
    private FirebaseService firebase;
    private MockMvc mvc;

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        given(firebase.getUserIdFromIdToken("accepted")).willReturn("test-patient-01");
    }

    @Test
    public void tablesAreNotReadable() throws Exception {
        for (String table : new String[]{"appointments", "chatMessages", "chatThreads", "medicalWorkers", "medicines", "offices", "patients"}) {
            assertNotFound(HttpMethod.GET, "/" + table);
            assertNotFound(HttpMethod.GET, "/" + table + "/1");
        }
        assertNotFound(HttpMethod.GET, "/");
        assertNotFound(HttpMethod.GET, "/profile");
    }

    @Test
    public void rowsCannotBeDeleted() throws Exception {
        assertNotFound(HttpMethod.DELETE, "/chatMessages/1");
    }

    private void assertNotFound(HttpMethod method, String path) throws Exception {
        int status = mvc.perform(request(method, "https://localhost" + path).header("X-Firebase-Auth", "accepted"))
                .andReturn().getResponse().getStatus();
        assertEquals(404, status, method + " " + path);
    }
}
