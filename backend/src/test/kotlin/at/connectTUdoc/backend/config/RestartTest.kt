package at.connectTUdoc.backend.config;

import at.connectTUdoc.backend.BackendApplication;
import at.connectTUdoc.backend.dao.OfficeRepository;
import at.connectTUdoc.backend.model.Office;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * QR-06: Data survives a restart. Starts the application twice with its real settings, not the test settings.
 */
public class RestartTest {

    private static final int DEMO_OFFICES = 8;

    private static final PostgreSQLContainer DATABASE = new PostgreSQLContainer("postgres:17-alpine");

    @BeforeAll
    static void startDatabase() {
        DATABASE.start();
    }

    @AfterAll
    static void stopDatabase() {
        DATABASE.stop();
    }

    @Test
    public void savedDataIsStillThereAfterARestart() {
        Long id;
        try (ConfigurableApplicationContext firstStart = start()) {
            OfficeRepository offices = firstStart.getBean(OfficeRepository.class);
            assertEquals(DEMO_OFFICES, offices.count());
            Office office = new Office();
            office.setName("Saved before the restart");
            id = offices.save(office).getId();
        }

        try (ConfigurableApplicationContext secondStart = start()) {
            OfficeRepository offices = secondStart.getBean(OfficeRepository.class);
            assertTrue(offices.existsById(id));
            assertEquals(DEMO_OFFICES + 1, offices.count(), "the demo data is loaded only once");
        }
    }

    private static ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(BackendApplication.class).run(
                "--spring.config.location=file:src/main/resources/",
                "--DB_URL=" + DATABASE.getJdbcUrl(),
                "--DB_USERNAME=" + DATABASE.getUsername(),
                "--DB_PASSWORD=" + DATABASE.getPassword(),
                "--spring.profiles.active=demo",
                "--server.port=0",
                "--server.ssl.enabled=false");
    }
}
