package at.connectTUdoc.backend.common.application

import com.google.firebase.FirebaseException

/** Notifications to the devices of the users. Without a Firebase project, all functions do nothing. */
interface FirebaseService {

    @Throws(FirebaseException::class)
    fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String)

    /** @param registrationToken identifies the device and comes from the client */
    @Throws(FirebaseException::class)
    fun subscribeToTopic(registrationToken: String, topic: String)
}
