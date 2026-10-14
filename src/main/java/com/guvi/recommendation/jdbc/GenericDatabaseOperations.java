package com.guvi.recommendation.jdbc;

import java.util.List;
import java.util.Optional;

/**
 * Collections & Generics: Generic Database Operations Contract.
 * Demonstrates Java Generics <T, ID> for type-safe data access operations.
 */
public interface GenericDatabaseOperations<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);

    long count();
}
