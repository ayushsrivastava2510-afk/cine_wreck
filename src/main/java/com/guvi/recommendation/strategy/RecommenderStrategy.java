package com.guvi.recommendation.strategy;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import java.util.List;

/**
 * OOP Core: Interface defining recommendation strategy contract.
 * Demonstrates Strategy Design Pattern and Interface-driven architecture.
 */
public interface RecommenderStrategy {

    /**
     * Polymorphic recommendation execution.
     *
     * @param userId the user ID to compute recommendations for
     * @param limit maximum recommendations count
     * @return list of recommended media items
     */
    List<RecommendationResponseDto> recommend(Long userId, int limit);

    /**
     * Strategy identifier name.
     */
    String getStrategyName();
}
