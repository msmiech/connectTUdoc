package at.connectTUdoc.backend.security;

import at.connectTUdoc.backend.utils.FreshTables;
import org.springframework.context.annotation.Import;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * SEC-02: the backend stores no encryption keys.
 */
@Import(FreshTables.class)
@DataJpaTest(showSql = false)
public class NoStoredKeysTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    public void noEntityHasAFieldForAKey() {
        List<String> fields = entityManager.getMetamodel().getManagedTypes().stream()
                .flatMap(type -> type.getAttributes().stream()
                        .map(field -> type.getJavaType().getSimpleName() + "." + field.getName()))
                .collect(Collectors.toList());

        assertFalse(fields.isEmpty(), "no fields found, the test checks nothing");
        assertEquals(emptyList(), fields.stream()
                .filter(field -> field.toLowerCase().endsWith("key"))
                .collect(Collectors.toList()));
    }
}
