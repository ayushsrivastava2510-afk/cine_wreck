package com.guvi.recommendation.repository;

import com.guvi.recommendation.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryIgnoreCase(String category);
    List<Product> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    Optional<Product> findByTitleIgnoreCase(String title);
    boolean existsByTitleIgnoreCase(String title);
}
