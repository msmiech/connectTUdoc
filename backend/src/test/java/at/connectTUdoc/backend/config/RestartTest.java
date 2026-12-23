package at.connectTUdoc.backend.config;

import at.connectTUdoc.backend.BackendApplication;
import at.connectTUdoc.backend.dao.OfficeRepository;
import at.connectTUdoc.backend.model.Office;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.rules.ExternalResource;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * QR-06: Data survives a restart. Starts the application twice with its real settings, not the test settings.
 */
public class RestartTest {

    private static final int DEMO_OFFICES = 8;

    private static final PostgreSQLContainer DATABASE = new PostgreSQLContainer("postgres:17-alpine");

    @ClassRule
    public static final ExternalResource RUNNING_DATABASE = new ExternalResource() {
        @Override
        protected void before() {
            DATABASE.start();
        }

        @Override
        protected void after() {
            DATABASE.stop();
        }
    };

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
            assertEquals("the demo data is loaded only once", DEMO_OFFICES + 1, offices.count());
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
