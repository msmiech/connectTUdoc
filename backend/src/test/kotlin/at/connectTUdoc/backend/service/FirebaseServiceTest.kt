package at.connectTUdoc.backend.service;

import at.connectTUdoc.backend.exception.UserNotAuthenticatedException;
import at.connectTUdoc.backend.service.impl.FirebaseServiceImpl;
import com.google.api.core.ApiFuture;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
public class FirebaseServiceTest {

    private static final String ID_TOKEN = "123456789";
    private static final String USER_ID = "987654321";

    private FirebaseService firebaseService;
    private FirebaseAuth firebaseAuth;
    private ApiFuture apiFuture;
    private FirebaseToken firebaseToken;
    private UserRecord userRecord;

    @BeforeEach
    public void setUP() {
        firebaseToken = Mockito.mock(FirebaseToken.class);
        firebaseAuth = Mockito.mock(FirebaseAuth.class);
        apiFuture = Mockito.mock(ApiFuture.class);
        userRecord = Mockito.mock(UserRecord.class);

        firebaseService = new FirebaseServiceImpl(() -> firebaseAuth);
    }

    @Test
    public void getUserIdFromIdToken_Correct() throws Exception {
        Mockito.when(firebaseToken.getUid()).thenReturn(USER_ID);
        Mockito.when(apiFuture.get()).thenReturn(firebaseToken);
        Mockito.when(firebaseAuth.verifyIdTokenAsync(ID_TOKEN)).thenReturn(apiFuture);

        assertEquals(USER_ID, firebaseService.getUserIdFromIdToken(ID_TOKEN));
    }

    @Test
    public void getUserIdFromIdToken_ThrowsUserNotAuthenticatedException() throws Exception {
        Mockito.when(apiFuture.get()).thenThrow(ExecutionException.class);
        Mockito.when(firebaseAuth.verifyIdTokenAsync(ID_TOKEN)).thenReturn(apiFuture);

        assertThrows(UserNotAuthenticatedException.class, () -> firebaseService.getUserIdFromIdToken(ID_TOKEN));
    }

    @Test
    public void getUserByUid_Correct() throws Exception {
        Mockito.when(userRecord.getUid()).thenReturn(USER_ID);
        Mockito.when(firebaseAuth.getUser(USER_ID)).thenReturn(userRecord);

        assertEquals(USER_ID, firebaseService.getUserByUid(USER_ID).getUid());
    }

    @Test
    public void getUserByUid_ThrowsFirebaseAuthException() throws Exception {
        Mockito.when(firebaseAuth.getUser(USER_ID)).thenThrow(FirebaseAuthException.class);

        assertThrows(FirebaseAuthException.class, () -> firebaseService.getUserByUid(USER_ID));
    }

}
