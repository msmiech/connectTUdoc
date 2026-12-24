package at.connectTUdoc.backend.security

import at.connectTUdoc.backend.utils.FreshTables
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import

/**
 * SEC-02: the backend stores no encryption keys.
 */
@Import(FreshTables::class)
@DataJpaTest(showSql = false)
class NoStoredKeysTest {

    @Autowired
    private lateinit var entityManager: EntityManager

    @Test
    fun noEntityHasAFieldForAKey() {
        val fields = entityManager.metamodel.managedTypes.flatMap { type ->
            type.attributes.map { "${type.javaType.simpleName}.${it.name}" }
        }

        assertFalse(fields.isEmpty(), "no fields found, the test checks nothing")
        assertEquals(emptyList<String>(), fields.filter { it.lowercase().endsWith("key") })
    }
}
