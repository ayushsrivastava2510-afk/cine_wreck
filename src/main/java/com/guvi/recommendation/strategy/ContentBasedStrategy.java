package com.guvi.recommendation.strategy;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import com.guvi.recommendation.service.ContentBasedRecommender;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Concrete implementation of RecommenderStrategy for Content-Based filtering.
 */
@Component("contentBasedStrategy")
public class ContentBasedStrategy implements RecommenderStrategy {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final WatchlistItemRepository watchlistRepository;
    private final InteractionRepository interactionRepository;
    private final ContentBasedRecommender contentRecommender;

    public ContentBasedStrategy(UserRepository userRepository,
                                ProductRepository productRepository,
                                UserPreferenceRepository preferenceRepository,
                                WatchlistItemRepository watchlistRepository,
                                InteractionRepository interactionRepository,
                                ContentBasedRecommender contentRecommender) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.preferenceRepository = preferenceRepository;
        this.watchlistRepository = watchlistRepository;
        this.interactionRepository = interactionRepository;
        this.contentRecommender = contentRecommender;
    }

    @Override
    public List<RecommendationResponseDto> recommend(Long userId, int limit) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return Collections.emptyList();

        UserPreference preference = preferenceRepository.findByUserId(userId).orElse(null);
        List<WatchlistItem> watchlist = watchlistRepository.findByUserIdOrderByAddedAtDesc(userId);
        List<Interaction> interactions = interactionRepository.findByUserId(userId);
        List<Product> allProducts = productRepository.findAll();

        Set<Long> consumedIds = new HashSet<>();
        for (Interaction i : interactions) {
            if (i.getInteractionType() == InteractionType.WATCHED) {
                consumedIds.add(i.getProduct().getId());
            }
        }

        List<ContentBasedRecommender.ScoredProduct> scored = contentRecommender.recommend(
                preference, watchlist, interactions, allProducts, consumedIds
        );

        Set<Long> watchlistProductIds = watchlist.stream()
                .map(w -> w.getMediaItem().getId())
                .collect(Collectors.toSet());

        return scored.stream()
                .limit(limit)
                .map(sp -> {
                    Product p = sp.getProduct();
                    boolean inWl = watchlistProductIds.contains(p.getId());
                    double matchPercent = Math.round(Math.min(99.0, Math.max(50.0, sp.getScore() * 100.0)) * 10.0) / 10.0;
                    return new RecommendationResponseDto(
                            p.getId(), p.getTitle(), p.getMediaType().name(), p.getCategory(),
                            p.getGenres(), p.getDirector(), p.getCast(), p.getReleaseYear(),
                            p.getEra(), p.getCountry(), p.getLanguage(), p.getDuration(),
                            p.getDescription(), p.getPrice(), p.getRating(), p.getImageUrl(),
                            matchPercent, sp.getMatchReason(), getStrategyName(), inWl, false,
                            p.getImdbId(), p.getImdbUrl()
                    );
                })
                .collect(Collectors.toList());
    }

    @Override
    public String getStrategyName() {
        return "CONTENT_BASED";
    }
}
