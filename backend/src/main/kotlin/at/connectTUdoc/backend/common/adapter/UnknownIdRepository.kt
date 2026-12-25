package at.connectTUdoc.backend.common.adapter

import jakarta.persistence.CascadeType
import jakarta.persistence.EntityManager
import jakarta.persistence.GeneratedValue
import jakarta.persistence.ManyToMany
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import org.hibernate.Hibernate
import org.springframework.beans.BeanWrapperImpl
import org.springframework.data.jpa.repository.support.JpaEntityInformation
import org.springframework.data.jpa.repository.support.SimpleJpaRepository
import org.springframework.transaction.annotation.Transactional
import org.springframework.util.ReflectionUtils
import java.lang.reflect.Field
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Callers may send new records with an ID that they made up. Such records are stored under a new ID.
 * Hibernate did this by itself up to version 6.5; since 6.6 it refuses to store them.
 */
class UnknownIdRepository<T : Any, ID : Any>(
    private val entityInformation: JpaEntityInformation<T, *>,
    private val entityManager: EntityManager
) : SimpleJpaRepository<T, ID>(entityInformation, entityManager) {

    @Transactional
    override fun <S : T> save(entity: S): S {
        if (entityInformation.isNew(entity)) {
            return super.save(entity)
        }
        val unknownIds = IdentityHashMap<Any, Any>()
        collectUnknownIds(entity, unknownIds, Collections.newSetFromMap(IdentityHashMap()))
        unknownIds.keys.forEach { setId(it, null) }
        try {
            return entityManager.merge(entity)
        } finally {
            unknownIds.forEach { (record, id) -> setId(record, id) } // the caller's object stays as it was
        }
    }

    /** Follows the same links that Hibernate follows when it stores the record. */
    private fun collectUnknownIds(entity: Any, unknownIds: MutableMap<Any, Any>, visited: MutableSet<Any>) {
        if (!visited.add(entity)) {
            return
        }
        val type = Hibernate.getClass(entity)
        for (attribute in entityManager.metamodel.entity(type).attributes) {
            val field = attribute.javaMember as Field
            ReflectionUtils.makeAccessible(field)
            val value = ReflectionUtils.getField(field, Hibernate.unproxy(entity)) ?: continue
            if (field.isAnnotationPresent(GeneratedValue::class.java)) {
                if (entityManager.find(type, value) == null) {
                    unknownIds[entity] = value
                }
            } else if (field.isStoredAlong() && Hibernate.isInitialized(value)) {
                val records = value as? Collection<*> ?: listOf(value)
                records.filterNotNull().forEach { collectUnknownIds(it, unknownIds, visited) }
            }
        }
    }

    private fun Field.isStoredAlong(): Boolean {
        val cascade: Array<CascadeType>? = getAnnotation(OneToOne::class.java)?.cascade
            ?: getAnnotation(OneToMany::class.java)?.cascade
            ?: getAnnotation(ManyToMany::class.java)?.cascade
        return !cascade.isNullOrEmpty()
    }

    private fun setId(entity: Any, id: Any?) = BeanWrapperImpl(entity).setPropertyValue("id", id)
}
