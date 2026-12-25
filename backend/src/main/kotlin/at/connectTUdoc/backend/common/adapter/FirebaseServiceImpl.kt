package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.common.application.FirebaseService
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import org.springframework.stereotype.Service

@Service
class FirebaseServiceImpl : FirebaseService {

    @Throws(FirebaseException::class)
    override fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String) {
        val message = Message.builder()
            .putData("notificationTitle", notificationTitle)
            .putData("notificationBody", notificationBody)
            .putData("data", data)
            .setTopic(topic)
            .build()
        messaging()?.send(message)
    }

    @Throws(FirebaseException::class)
    override fun subscribeToTopic(registrationToken: String, topic: String) {
        messaging()?.subscribeToTopic(listOf(registrationToken), topic)
    }

    private fun messaging(): FirebaseMessaging? =
        if (FirebaseApp.getApps().isEmpty()) null else FirebaseMessaging.getInstance()
}
