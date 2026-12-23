package at.connectTUdoc.backend;

import at.connectTUdoc.backend.dao.UnknownIdRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import at.connectTUdoc.backend.helper.MedConnectConstants;
import at.connectTUdoc.backend.property.FileStorageProperties;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;

/**
 * This class represents the entry point of the application.
 */
@SpringBootApplication
@EnableJpaRepositories(repositoryBaseClass = UnknownIdRepository.class)
@EnableConfigurationProperties({
        FileStorageProperties.class
})
public class BackendApplication {

    private static final Logger LOG = LoggerFactory.getLogger(BackendApplication.class);

    /**
     * Entry point of the application
     *
     * @param args all optional arguments to set
     */
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);

        try {
            // This requires a firebase.serviceAccountKey.json file with a valid firebase key to work
            InputStream serviceAccount = new ClassPathResource("/firebase.serviceAccountKey.json").getInputStream();

            FirebaseOptions options = new FirebaseOptions.Builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setDatabaseUrl(MedConnectConstants.FIREBASE_URL)
                .build();

            FirebaseApp.initializeApp(options);
        } catch (Exception e) {
            LOG.error(e.getMessage(), e.getCause());
        }
    }
}
