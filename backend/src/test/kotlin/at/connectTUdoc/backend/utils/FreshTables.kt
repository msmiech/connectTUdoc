package at.connectTUdoc.backend.utils;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Every test context starts with fresh tables and the test data.
 * Flyway only allows this where the test settings switch cleaning on.
 */
@Configuration
@ConditionalOnProperty(name = "spring.flyway.clean-disabled", havingValue = "false")
public class FreshTables {

    @Bean
    public FlywayMigrationStrategy cleanAndMigrate() {
        return flyway -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
