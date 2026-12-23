package at.connectTUdoc.backend.dao;

import jakarta.persistence.*;
import org.hibernate.Hibernate;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Callers may send new records with an ID that they made up. Such records are stored under a new ID.
 * Hibernate did this by itself up to version 6.5; since 6.6 it refuses to store them.
 */
public class UnknownIdRepository<T, ID> extends SimpleJpaRepository<T, ID> {

    private final JpaEntityInformation<T, ?> entityInformation;
    private final EntityManager entityManager;

    public UnknownIdRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityInformation = entityInformation;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public <S extends T> S save(S entity) {
        if (entityInformation.isNew(entity)) {
            return super.save(entity);
        }
        Map<Object, Object> unknownIds = new IdentityHashMap<>();
        collectUnknownIds(entity, unknownIds, new IdentityHashMap<>());
        unknownIds.keySet().forEach(record -> setId(record, null));
        try {
            return entityManager.merge(entity);
        } finally {
            unknownIds.forEach(this::setId); // the caller's object stays as it was
        }
    }

    /** Follows the same links that Hibernate follows when it stores the record. */
    private void collectUnknownIds(Object entity, Map<Object, Object> unknownIds, Map<Object, Object> visited) {
        if (entity == null || visited.put(entity, entity) != null) {
            return;
        }
        for (var attribute : entityManager.getMetamodel().entity(Hibernate.getClass(entity)).getAttributes()) {
            Field field = (Field) attribute.getJavaMember();
            ReflectionUtils.makeAccessible(field);
            Object value = ReflectionUtils.getField(field, Hibernate.unproxy(entity));
            if (field.isAnnotationPresent(GeneratedValue.class)) {
                if (value != null && entityManager.find(Hibernate.getClass(entity), value) == null) {
                    unknownIds.put(entity, value);
                }
            } else if (isStoredAlong(field) && Hibernate.isInitialized(value)) {
                Collection<?> records = value instanceof Collection<?> many ? many : value == null ? List.of() : List.of(value);
                records.forEach(record -> collectUnknownIds(record, unknownIds, visited));
            }
        }
    }

    private static boolean isStoredAlong(Field field) {
        return field.isAnnotationPresent(OneToOne.class) && field.getAnnotation(OneToOne.class).cascade().length > 0
                || field.isAnnotationPresent(OneToMany.class) && field.getAnnotation(OneToMany.class).cascade().length > 0
                || field.isAnnotationPresent(ManyToMany.class) && field.getAnnotation(ManyToMany.class).cascade().length > 0;
    }

    private void setId(Object entity, Object id) {
        new BeanWrapperImpl(entity).setPropertyValue("id", id);
    }
}
