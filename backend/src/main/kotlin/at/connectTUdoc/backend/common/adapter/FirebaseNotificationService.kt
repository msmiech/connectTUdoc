package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.common.application.NotificationException
import at.connectTUdoc.backend.common.application.NotificationService
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import org.springframework.stereotype.Service

/** Without a Firebase project, all functions do nothing. */
@Service
class FirebaseNotificationService : NotificationService {

    override fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String) {
        val message = Message.builder()
            .putData("notificationTitle", notificationTitle)
            .putData("notificationBody", notificationBody)
            .putData("data", data)
            .setTopic(topic)
            .build()
        withFirebase { send(message) }
    }

    override fun subscribeToTopic(registrationToken: String, topic: String) {
        withFirebase { subscribeToTopic(listOf(registrationToken), topic) }
    }

    private fun withFirebase(action: FirebaseMessaging.() -> Unit) {
        if (FirebaseApp.getApps().isEmpty()) {
            return
        }
        try {
            FirebaseMessaging.getInstance().action()
        } catch (e: FirebaseException) {
            throw NotificationException(e)
        }
    }
}
