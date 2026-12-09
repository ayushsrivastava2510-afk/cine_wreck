package com.guvi.recommendation.strategy;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import com.guvi.recommendation.service.CollaborativeFilteringRecommender;
import com.guvi.recommendation.service.ContentBasedRecommender;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete implementation of RecommenderStrategy for Collaborative Filtering.
 */
@Component("collaborativeFilteringStrategy")
public class CollaborativeFilteringStrategy implements RecommenderStrategy {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InteractionRepository interactionRepository;
    private final WatchlistItemRepository watchlistRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final ContentBasedRecommender contentRecommender;
    private final CollaborativeFilteringRecommender collabRecommender;

    public CollaborativeFilteringStrategy(UserRepository userRepository,
                                          ProductRepository productRepository,
                                          InteractionRepository interactionRepository,
                                          WatchlistItemRepository watchlistRepository,
                                          UserPreferenceRepository preferenceRepository,
                                          ContentBasedRecommender contentRecommender,
                                          CollaborativeFilteringRecommender collabRecommender) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.interactionRepository = interactionRepository;
        this.watchlistRepository = watchlistRepository;
        this.preferenceRepository = preferenceRepository;
        this.contentRecommender = contentRecommender;
        this.collabRecommender = collabRecommender;
    }

    @Override
    public List<RecommendationResponseDto> recommend(Long userId, int limit) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return Collections.emptyList();

        List<Interaction> allInteractions = interactionRepository.findAll();
        List<Product> allProducts = productRepository.findAll();
        List<WatchlistItem> watchlist = watchlistRepository.findByUserIdOrderByAddedAtDesc(userId);

        Set<Long> consumedIds = new HashSet<>();
        for (Interaction i : interactionRepository.findByUserId(userId)) {
            if (i.getInteractionType() == InteractionType.WATCHED) {
                consumedIds.add(i.getProduct().getId());
            }
        }

        List<CollaborativeFilteringRecommender.ScoredProduct> scored = collabRecommender.recommend(
                userId, allInteractions, allProducts, consumedIds, 5
        );

        Set<Long> watchlistProductIds = watchlist.stream()
                .map(w -> w.getMediaItem().getId())
                .collect(Collectors.toSet());

        List<RecommendationResponseDto> results = new ArrayList<>();

        if (scored.isEmpty()) {
            UserPreference preference = preferenceRepository.findByUserId(userId).orElse(null);
            List<ContentBasedRecommender.ScoredProduct> fallback = contentRecommender.recommend(
                    preference, watchlist, interactionRepository.findByUserId(userId), allProducts, consumedIds
            );
            for (ContentBasedRecommender.ScoredProduct sp : fallback) {
                Product p = sp.getProduct();
                boolean inWl = watchlistProductIds.contains(p.getId());
                double matchPercent = Math.round(Math.min(99.0, Math.max(50.0, sp.getScore() * 100.0)) * 10.0) / 10.0;
                results.add(new RecommendationResponseDto(
                        p.getId(), p.getTitle(), p.getMediaType().name(), p.getCategory(),
                        p.getGenres(), p.getDirector(), p.getCast(), p.getReleaseYear(),
                        p.getEra(), p.getCountry(), p.getLanguage(), p.getDuration(),
                        p.getDescription(), p.getPrice(), p.getRating(), p.getImageUrl(),
                        matchPercent, "Collaborative cold-start fallback (Content-aware)",
                        getStrategyName(), inWl, false, p.getImdbId(), p.getImdbUrl()
                ));
                if (results.size() >= limit) break;
            }
            return results;
        }

        for (CollaborativeFilteringRecommender.ScoredProduct sp : scored) {
            Product p = sp.getProduct();
            boolean inWl = watchlistProductIds.contains(p.getId());
            double matchPercent = Math.round(Math.min(99.0, Math.max(50.0, sp.getScore() * 100.0)) * 10.0) / 10.0;
            results.add(new RecommendationResponseDto(
                    p.getId(), p.getTitle(), p.getMediaType().name(), p.getCategory(),
                    p.getGenres(), p.getDirector(), p.getCast(), p.getReleaseYear(),
                    p.getEra(), p.getCountry(), p.getLanguage(), p.getDuration(),
                    p.getDescription(), p.getPrice(), p.getRating(), p.getImageUrl(),
                    matchPercent, sp.getMatchReason(),
                    getStrategyName(), inWl, false, p.getImdbId(), p.getImdbUrl()
            ));
            if (results.size() >= limit) break;
        }

        return results;
    }

    @Override
    public String getStrategyName() {
        return "COLLABORATIVE_FILTERING";
    }
}
