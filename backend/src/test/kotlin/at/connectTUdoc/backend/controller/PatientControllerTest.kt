package at.connectTUdoc.backend.controller;

import at.connectTUdoc.backend.controller.abstracts.AbstractWebTest;
import at.connectTUdoc.backend.service.FirebaseService;
import com.google.firebase.auth.UserRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * This abstract class contains the patient controller web testing cases
 */
public class PatientControllerTest extends AbstractWebTest {

    protected static final String URI_USER_AUTH = "/patient/current";

    private static final String ID_TOKEN_HEADER_NAME = "X-Firebase-Auth";
    private static final String ID_TOKEN = "idtokentitis";
    private static final String NEW_FIREBASE_USER_UID = "newuid12345";
    private static final String NEW_FIREBASE_USER_MAIL = "hans@huber.example";
    private static final String NEW_FIREBASE_USER_NAME = "Herbert Huber";
    private static final String KNOWN_FIREBASE_USER_UID = "test-patient-02";
    private static final String KNOWN_FIREBASE_USER_MAIL = "franz@patient.example";
    private static final String KNOWN_FIREBASE_USER_NAME = "Franz Walder";

    @MockitoBean
    private FirebaseService firebaseService;
    @MockitoBean
    private UserRecord userRecord;
    @MockitoBean
    Authentication authentication;
    @MockitoBean
    SecurityContext securityContext;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Test
    public void userAuth_shouldCreateNewMedconnectUserIfNotAlreadyPresent() throws Exception {
        Mockito.when(userRecord.getEmail()).thenReturn(NEW_FIREBASE_USER_MAIL);
        Mockito.when(userRecord.getDisplayName()).thenReturn(NEW_FIREBASE_USER_NAME);
        Mockito.when(firebaseService.getUserByUid(NEW_FIREBASE_USER_UID)).thenReturn(userRecord);
        Mockito.when(authentication.getName()).thenReturn(NEW_FIREBASE_USER_UID);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);


        MvcResult mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_USER_AUTH)).andReturn();

        int status = mvcResult.getResponse().getStatus();
        assertEquals(200, status);

        String content = mvcResult.getResponse().getContentAsString();
        assertEquals("{\"id\":4,\"uid\":\"newuid12345\",\"preTitle\":\"\",\"firstName\":\"Herbert\",\"lastName\":\"Huber\",\"posTitle\":\"\",\"eMail\":\"hans@huber.example\",\"svnr\":\"\"}", content);
    }

    @Test
    public void userAuth_shouldReturnUserIfAlreadyPresent() throws Exception {
        Mockito.when(userRecord.getEmail()).thenReturn(KNOWN_FIREBASE_USER_MAIL);
        Mockito.when(userRecord.getDisplayName()).thenReturn(KNOWN_FIREBASE_USER_NAME);
        Mockito.when(firebaseService.getUserByUid(KNOWN_FIREBASE_USER_UID)).thenReturn(userRecord);
        Mockito.when(authentication.getName()).thenReturn(KNOWN_FIREBASE_USER_UID);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        MvcResult mvcResult = mvc.perform(MockMvcRequestBuilders.get(URI_USER_AUTH)).andReturn();

        int status = mvcResult.getResponse().getStatus();
        assertEquals(200, status);

        String content = mvcResult.getResponse().getContentAsString();
        assertEquals("{\"id\":2,\"uid\":\"test-patient-02\",\"preTitle\":\"\",\"firstName\":\"Franz\",\"lastName\":\"Walder\",\"posTitle\":\"Bsc.\",\"eMail\":\"franz@patient.example\",\"svnr\":\"2222111111\"}", content);
    }

}
