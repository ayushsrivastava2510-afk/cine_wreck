package com.guvi.recommendation.strategy;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import java.util.List;

/**
 * Common strategy interface for recommendation algorithms.
 */
public interface RecommenderStrategy {

    List<RecommendationResponseDto> recommend(Long userId, int limit);

    String getStrategyName();
}
