package at.connectTUdoc.backend.service

import com.google.firebase.FirebaseException

/** Notifications to the devices of the users. The login does not need Firebase. */
interface FirebaseService {

    /** @return the ID that Firebase gives the notification */
    @Throws(FirebaseException::class)
    fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String): String

    /** @param registrationToken identifies the device and comes from the client */
    @Throws(FirebaseException::class)
    fun subscribeToTopic(registrationToken: String, topic: String)
}
