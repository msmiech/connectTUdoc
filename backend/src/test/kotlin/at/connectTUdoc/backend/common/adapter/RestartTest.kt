package at.connectTUdoc.backend.common.adapter

import at.connectTUdoc.backend.BackendApplication
import at.connectTUdoc.backend.office.application.OfficeRepository
import at.connectTUdoc.backend.office.domain.Office
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.context.ConfigurableApplicationContext
import org.testcontainers.postgresql.PostgreSQLContainer

private const val DEMO_OFFICES = 8L

/**
 * QR-06: Data survives a restart. Starts the application twice with its real settings, not the test settings.
 */
class RestartTest {

    @Test
    fun savedDataIsStillThereAfterARestart() {
        val id = start().use { firstStart ->
            val offices = firstStart.getBean(OfficeRepository::class.java)
            assertEquals(DEMO_OFFICES, offices.count())
            offices.save(Office().apply { name = "Saved before the restart" }).id!!
        }

        start().use { secondStart ->
            val offices = secondStart.getBean(OfficeRepository::class.java)
            assertTrue(offices.existsById(id))
            assertEquals(DEMO_OFFICES + 1, offices.count(), "the demo data is loaded only once")
        }
    }

    private fun start(): ConfigurableApplicationContext =
        SpringApplicationBuilder(BackendApplication::class.java).run(
            "--spring.config.location=file:src/main/resources/",
            "--DB_URL=${database.jdbcUrl}",
            "--DB_USERNAME=${database.username}",
            "--DB_PASSWORD=${database.password}",
            "--LOGIN_ISSUER=https://login.example.org",
            "--LOGIN_AUDIENCE=connecttudoc-test",
            "--spring.profiles.active=demo",
            "--server.port=0",
            "--server.ssl.enabled=false"
        )

    companion object {
        private val database = PostgreSQLContainer("postgres:17-alpine")

        @BeforeAll
        @JvmStatic
        fun startDatabase() = database.start()

        @AfterAll
        @JvmStatic
        fun stopDatabase() = database.stop()
    }
}
