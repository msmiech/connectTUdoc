package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.service.FirebaseService
import com.google.firebase.FirebaseException
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import org.springframework.stereotype.Service

@Service
class FirebaseServiceImpl : FirebaseService {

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
