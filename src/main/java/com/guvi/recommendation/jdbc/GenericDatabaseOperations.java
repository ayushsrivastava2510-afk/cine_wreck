package com.guvi.recommendation.jdbc;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Collections & Generics: Generic Database Operations Contract.
 * Demonstrates Java Generics <T, ID> for type-safe data access operations,
 * along with bounded wildcards (<? extends T>), default interface methods,
 * and batch processing signatures.
 */
public interface GenericDatabaseOperations<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);

    long count();

    /**
     * Default method demonstrating Java 8+ interface evolution.
     */
    default boolean existsById(ID id) {
        return findById(id).isPresent();
    }

    /**
     * Bounded Wildcard Generics: Accepts any collection of subclasses of T for batch insertion.
     * Demonstrates pure JDBC executeBatch() contract.
     *
     * @param entities list of entities (or sub-types) to insert/update in batch
     * @return array of update counts corresponding to each statement in the batch
     */
    int[] saveBatch(List<? extends T> entities);

    /**
     * Bounded Wildcard Generics: Bulk save operation for any iterable of T or sub-types.
     *
     * @param entities iterable of entities
     * @return list of persisted entities
     */
    List<T> saveAll(Iterable<? extends T> entities);

    /**
     * Static helper method in interface for fail-fast entity validation.
     */
    static <E> void validateEntity(E entity) {
        Objects.requireNonNull(entity, "Database entity cannot be null");
    }
}
