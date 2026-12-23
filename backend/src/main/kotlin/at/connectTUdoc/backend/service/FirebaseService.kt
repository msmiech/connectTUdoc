package at.connectTUdoc.backend.service

import com.google.firebase.FirebaseException
import com.google.firebase.auth.UserRecord

/** Everything the backend asks Firebase. */
interface FirebaseService {

    /** Throws UserNotAuthenticatedException if Firebase refuses the token. */
    fun getUserIdFromIdToken(idToken: String): String

    @Throws(FirebaseException::class)
    fun getUserByUid(uid: String): UserRecord

    /** @return the ID that Firebase gives the notification */
    @Throws(FirebaseException::class)
    fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String): String

    /** @param registrationToken identifies the device and comes from the client */
    @Throws(FirebaseException::class)
    fun subscribeToTopic(registrationToken: String, topic: String)
}
