package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.exception.UserNotAuthenticatedException
import at.connectTUdoc.backend.service.FirebaseService
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.UserRecord
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import java.util.concurrent.ExecutionException
import java.util.function.Supplier
import org.springframework.stereotype.Service

@Service
class FirebaseServiceImpl() : FirebaseService {

    // Fetched on each call, because Firebase is only set up after the application has started
    private var firebaseAuth: Supplier<FirebaseAuth> = Supplier { FirebaseAuth.getInstance() }

    constructor(firebaseAuth: Supplier<FirebaseAuth>) : this() {
        this.firebaseAuth = firebaseAuth
    }

    override fun getUserIdFromIdToken(idToken: String): String =
        try {
            firebaseAuth.get().verifyIdTokenAsync(idToken).get().uid
        } catch (e: InterruptedException) {
            throw UserNotAuthenticatedException("User nicht angemeldet")
        } catch (e: ExecutionException) {
            throw UserNotAuthenticatedException("User nicht angemeldet")
        }

    @Throws(FirebaseAuthException::class)
    override fun getUserByUid(uid: String): UserRecord = firebaseAuth.get().getUser(uid)

    @Throws(FirebaseException::class)
    override fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String): String {
        val message = Message.builder()
            .putData("notificationTitle", notificationTitle)
            .putData("notificationBody", notificationBody)
            .putData("data", data)
            .setTopic(topic)
            .build()
        return FirebaseMessaging.getInstance().send(message)
    }

    @Throws(FirebaseException::class)
    override fun subscribeToTopic(registrationToken: String, topic: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(listOf(registrationToken), topic)
    }
}
