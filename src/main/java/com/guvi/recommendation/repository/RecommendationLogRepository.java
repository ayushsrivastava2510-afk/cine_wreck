package com.guvi.recommendation.repository;

import com.guvi.recommendation.model.RecommendationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationLogRepository extends JpaRepository<RecommendationLog, Long> {
    long countByClickedTrue();
    long countByPurchasedTrue();
    List<RecommendationLog> findByUserId(Long userId);
    List<RecommendationLog> findTop50ByOrderByTimestampDesc();
}
