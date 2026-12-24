package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.exception.UserNotAuthenticatedException
import at.connectTUdoc.backend.service.impl.FirebaseServiceImpl
import com.google.api.core.ApiFuture
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseToken
import com.google.firebase.auth.UserRecord
import java.util.concurrent.ExecutionException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.BDDMockito.given
import org.mockito.Mockito.mock

private const val ID_TOKEN = "123456789"
private const val USER_ID = "987654321"

/**
 * Service Tests for CRUD operations are no benefit, cause there is no ongoing manipulation threw the service-layer.
 * For example some methods are shown to show how to mock these methods.
 */
class FirebaseServiceTest {

    private val firebaseToken = mock<FirebaseToken>()
    private val firebaseAuth = mock<FirebaseAuth>()
    private val apiFuture = mock<ApiFuture<FirebaseToken>>()
    private val userRecord = mock<UserRecord>()

    private val firebaseService: FirebaseService = FirebaseServiceImpl { firebaseAuth }

    @Test
    fun getUserIdFromIdToken_Correct() {
        given(firebaseToken.uid).willReturn(USER_ID)
        given(apiFuture.get()).willReturn(firebaseToken)
        given(firebaseAuth.verifyIdTokenAsync(ID_TOKEN)).willReturn(apiFuture)

        assertEquals(USER_ID, firebaseService.getUserIdFromIdToken(ID_TOKEN))
    }

    @Test
    fun getUserIdFromIdToken_ThrowsUserNotAuthenticatedException() {
        given(apiFuture.get()).willThrow(ExecutionException::class.java)
        given(firebaseAuth.verifyIdTokenAsync(ID_TOKEN)).willReturn(apiFuture)

        assertThrows<UserNotAuthenticatedException> { firebaseService.getUserIdFromIdToken(ID_TOKEN) }
    }

    @Test
    fun getUserByUid_Correct() {
        given(userRecord.uid).willReturn(USER_ID)
        given(firebaseAuth.getUser(USER_ID)).willReturn(userRecord)

        assertEquals(USER_ID, firebaseService.getUserByUid(USER_ID).uid)
    }

    @Test
    fun getUserByUid_ThrowsFirebaseAuthException() {
        given(firebaseAuth.getUser(USER_ID)).willThrow(FirebaseAuthException::class.java)

        assertThrows<FirebaseAuthException> { firebaseService.getUserByUid(USER_ID) }
    }
}
