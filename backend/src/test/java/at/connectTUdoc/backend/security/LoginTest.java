package at.connectTUdoc.backend.security;

import at.connectTUdoc.backend.BackendApplication;
import at.connectTUdoc.backend.exception.UserNotAuthenticatedException;
import at.connectTUdoc.backend.service.FirebaseService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SEC-01, SEC-08: requests go through the real security filter chain. Only Firebase itself is replaced.
 * The tests describe the login as it was in 2019, so that an upgrade cannot change it unnoticed.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = BackendApplication.class)
public class LoginTest {

    private static final String TOKEN_HEADER = "X-Firebase-Auth";
    private static final String STAFF_UID = "test-staff-01"; // office worker in the test data
    private static final String PROTECTED = "/medicalworker/fire";
    private static final String PUBLIC = "/office/1";

    @Autowired
    private WebApplicationContext context;
    @MockitoBean
    private FirebaseService firebase;
    private MockMvc mvc;

    @Before
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        given(firebase.getUserIdFromIdToken("accepted")).willReturn(STAFF_UID);
        given(firebase.getUserIdFromIdToken("rejected")).willThrow(new UserNotAuthenticatedException("rejected"));
    }

    private static MockHttpServletRequestBuilder https(String path) {
        return get("https://localhost" + path);
    }

    @Test
    public void protectedPage_withoutToken_isRefused() throws Exception {
        mvc.perform(https(PROTECTED)).andExpect(status().isForbidden());
    }

    @Test
    public void protectedPage_withEmptyToken_isRefused() throws Exception {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "")).andExpect(status().isForbidden());
    }

    @Test
    public void protectedPage_withRejectedToken_isRefused() throws Exception {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "rejected")).andExpect(status().isForbidden());
    }

    @Test
    public void protectedPage_withAcceptedToken_runsAsThatUser() throws Exception {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "accepted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uid").value(STAFF_UID));
    }

    @Test
    public void login_isNotRememberedForTheNextRequest() throws Exception {
        mvc.perform(https(PROTECTED).header(TOKEN_HEADER, "accepted")).andExpect(status().isOk());
        mvc.perform(https(PROTECTED)).andExpect(status().isForbidden());
    }

    @Test
    public void publicPages_needNoToken() throws Exception {
        for (String path : new String[]{"/office", PUBLIC, "/office/searchText/Mayer", "/office/searchTextNameOnly/Mayer",
                "/office/searchTextSpecialityNameOnly/Dentist", "/office/searchTextDoctorNameOnly/Mayer",
                "/appointment/available/1/10-12-2018"}) {
            mvc.perform(https(path)).andExpect(status().isOk());
        }
        verify(firebase, never()).getUserIdFromIdToken(any());
    }

    @Test
    public void publicPage_withRejectedToken_isRefused() throws Exception {
        mvc.perform(https(PUBLIC).header(TOKEN_HEADER, "rejected")).andExpect(status().isForbidden());
    }

    @Test
    public void plainHttp_isRedirectedToHttps() throws Exception {
        mvc.perform(get(PUBLIC)).andExpect(status().isFound()).andExpect(redirectedUrl("https://localhost" + PUBLIC));
    }
}
