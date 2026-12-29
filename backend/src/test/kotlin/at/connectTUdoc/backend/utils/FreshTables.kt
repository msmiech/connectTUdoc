package at.connectTUdoc.backend.utils

import org.flywaydb.core.Flyway
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.test.context.TestContext
import org.springframework.test.context.support.AbstractTestExecutionListener

/**
 * Every test context starts with fresh tables and the test data.
 * Flyway only allows this where the test settings switch cleaning on.
 */
@Configuration
@ConditionalOnProperty(name = ["spring.flyway.clean-disabled"], havingValue = "false")
class FreshTables {

    @Bean
    fun cleanAndMigrate() = FlywayMigrationStrategy(::refill)
}

/**
 * Spring keeps a context for later test classes, but all contexts of a process share one database.
 * Without this, a class could find the data and the used up IDs of the classes before it.
 * META-INF/spring.factories registers it for all tests.
 */
class FreshTablesForReusedContext : AbstractTestExecutionListener() {

    override fun beforeTestClass(testContext: TestContext) {
        if (testContext.hasApplicationContext()) {
            testContext.applicationContext.getBeanProvider(Flyway::class.java).ifAvailable(::refill)
        }
    }
}

private fun refill(flyway: Flyway) {
    flyway.clean()
    flyway.migrate()
}
