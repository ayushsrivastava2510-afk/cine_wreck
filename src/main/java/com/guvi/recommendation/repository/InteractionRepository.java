package com.guvi.recommendation.repository;

import com.guvi.recommendation.model.Interaction;
import com.guvi.recommendation.model.InteractionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findByUserId(Long userId);
    List<Interaction> findByProductId(Long productId);
    List<Interaction> findByUserIdAndProductId(Long userId, Long productId);
    long countByType(InteractionType type);
    List<Interaction> findTop50ByOrderByTimestampDesc();
}
