package com.guvi.recommendation.strategy;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.service.HybridRecommenderService;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Concrete implementation of RecommenderStrategy for Hybrid Multi-Model recommendation.
 */
@Component("hybridStrategy")
public class HybridStrategy implements RecommenderStrategy {

    private final HybridRecommenderService hybridService;

    public HybridStrategy(HybridRecommenderService hybridService) {
        this.hybridService = hybridService;
    }

    @Override
    public List<RecommendationResponseDto> recommend(Long userId, int limit) {
        List<RecommendationResponseDto> list = hybridService.getPersonalizedRecommendations(userId);
        if (list.size() > limit) {
            return list.subList(0, limit);
        }
        return list;
    }

    @Override
    public String getStrategyName() {
        return "HYBRID";
    }
}
