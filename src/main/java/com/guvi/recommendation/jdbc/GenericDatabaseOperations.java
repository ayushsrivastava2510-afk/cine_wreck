package com.guvi.recommendation.jdbc;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Generic persistence contract for JDBC repositories.
 */
public interface GenericDatabaseOperations<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);

    long count();

    default boolean existsById(ID id) {
        return findById(id).isPresent();
    }

    int[] saveBatch(List<? extends T> entities);

    List<T> saveAll(Iterable<? extends T> entities);

    static <E> void validateEntity(E entity) {
        Objects.requireNonNull(entity, "Database entity cannot be null");
    }
}
