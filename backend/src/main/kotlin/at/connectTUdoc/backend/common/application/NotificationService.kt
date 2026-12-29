package at.connectTUdoc.backend.common.application

/** Notifications to the devices of the users. */
interface NotificationService {

    @Throws(NotificationException::class)
    fun sendNotification(notificationTitle: String, notificationBody: String, data: String, topic: String)

    /** @param registrationToken identifies the device and comes from the client */
    @Throws(NotificationException::class)
    fun subscribeToTopic(registrationToken: String, topic: String)
}
