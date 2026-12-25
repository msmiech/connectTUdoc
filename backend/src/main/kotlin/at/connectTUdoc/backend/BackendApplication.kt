package at.connectTUdoc.backend

import at.connectTUdoc.backend.chat.adapter.FileStorageProperties
import at.connectTUdoc.backend.common.adapter.UnknownIdRepository
import at.connectTUdoc.backend.common.domain.MedConnectConstants
import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.core.io.ClassPathResource
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication
@EnableJpaRepositories(repositoryBaseClass = UnknownIdRepository::class)
@EnableConfigurationProperties(FileStorageProperties::class)
class BackendApplication

fun main(args: Array<String>) {
    runApplication<BackendApplication>(*args)
    connectToFirebase()
}

/** Needs firebase.serviceAccountKey.json. Without this file the backend runs, but cannot send notifications. */
private fun connectToFirebase() {
    val log = LoggerFactory.getLogger(BackendApplication::class.java)
    val key = ClassPathResource("/firebase.serviceAccountKey.json")
    if (!key.exists()) {
        log.warn("No firebase.serviceAccountKey.json, so nobody gets notifications")
        return
    }
    try {
        val credentials = key.inputStream.use { GoogleCredentials.fromStream(it) }
        FirebaseApp.initializeApp(
            FirebaseOptions.builder()
                .setCredentials(credentials)
                .setDatabaseUrl(MedConnectConstants.FIREBASE_URL)
                .build()
        )
    } catch (e: Exception) {
        log.error(e.message, e.cause)
    }
}
