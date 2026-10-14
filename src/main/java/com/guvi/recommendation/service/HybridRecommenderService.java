package com.guvi.recommendation.service;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.model.*;
import com.guvi.recommendation.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class HybridRecommenderService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final InteractionRepository interactionRepository;
    private final WatchlistItemRepository watchlistRepository;
    private final SystemSettingRepository settingRepository;
    private final RecommendationLogRepository logRepository;
    private final ContentBasedRecommender contentBasedRecommender;
    private final CollaborativeFilteringRecommender collaborativeFilteringRecommender;

    public HybridRecommenderService(ProductRepository productRepository,
                                    UserRepository userRepository,
                                    UserPreferenceRepository preferenceRepository,
                                    InteractionRepository interactionRepository,
                                    WatchlistItemRepository watchlistRepository,
                                    SystemSettingRepository settingRepository,
                                    RecommendationLogRepository logRepository,
                                    ContentBasedRecommender contentBasedRecommender,
                                    CollaborativeFilteringRecommender collaborativeFilteringRecommender) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.interactionRepository = interactionRepository;
        this.watchlistRepository = watchlistRepository;
        this.settingRepository = settingRepository;
        this.logRepository = logRepository;
        this.contentBasedRecommender = contentBasedRecommender;
        this.collaborativeFilteringRecommender = collaborativeFilteringRecommender;
    }

    public SystemSetting getEffectiveSettings() {
        return settingRepository.findTopByOrderByIdAsc().orElseGet(() -> {
            SystemSetting defaultSetting = new SystemSetting(
                    AlgorithmMode.HYBRID,
                    0.50,
                    0.50,
                    0.15,
                    6,
                    2
            );
            return settingRepository.save(defaultSetting);
        });
    }

    @Transactional
    public List<RecommendationResponseDto> getPersonalizedRecommendations(Long userId) {
        return getPersonalizedRecommendations(userId, 35);
    }

    @Transactional
    public List<RecommendationResponseDto> getPersonalizedRecommendations(Long userId, int limitRequested) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        SystemSetting settings = getEffectiveSettings();
        UserPreference preference = preferenceRepository.findByUserId(userId).orElse(null);
        List<Interaction> userInteractions = interactionRepository.findByUserId(userId);
        List<WatchlistItem> userWatchlist = watchlistRepository.findByUserIdOrderByAddedAtDesc(userId);
        List<Product> allProducts = productRepository.findAll();

        Set<Long> watchlistedProductIds = userWatchlist.stream()
                .map(w -> w.getMediaItem().getId())
                .collect(Collectors.toSet());

        Set<Long> watchedProductIds = userWatchlist.stream()
                .filter(w -> Boolean.TRUE.equals(w.getIsWatched()))
                .map(w -> w.getMediaItem().getId())
                .collect(Collectors.toSet());

        Set<Long> alreadyInteractedIds = userInteractions.stream()
                .map(i -> i.getProduct().getId())
                .collect(Collectors.toSet());

        int minInteractions = settings.getMinInteractionsRequired() != null ? settings.getMinInteractionsRequired() : 2;
        boolean isColdStart = (userInteractions.size() + userWatchlist.size()) < minInteractions;

        List<RecommendationResponseDto> finalResults = new ArrayList<>();

        if (settings.getAlgorithmMode() == AlgorithmMode.CONTENT_BASED || isColdStart) {
            // Pure Content-Based with Watchlist Anchoring
            List<ContentBasedRecommender.ScoredProduct> cbResults = contentBasedRecommender.recommend(
                    preference, userWatchlist, userInteractions, allProducts, watchedProductIds
            );

            for (ContentBasedRecommender.ScoredProduct sp : cbResults) {
                if (sp.getScore() >= settings.getSimilarityThreshold()) {
                    boolean inWl = watchlistedProductIds.contains(sp.getProduct().getId());
                    boolean isWd = watchedProductIds.contains(sp.getProduct().getId());
                    finalResults.add(toDto(sp.getProduct(), sp.getScore(), sp.getMatchReason(), "CONTENT_BASED", inWl, isWd));
                }
            }
        } else if (settings.getAlgorithmMode() == AlgorithmMode.COLLABORATIVE) {
            // Pure Collaborative Filtering
            List<Interaction> allInteractions = interactionRepository.findAll();
            List<CollaborativeFilteringRecommender.ScoredProduct> cfResults = collaborativeFilteringRecommender.recommend(
                    userId, allInteractions, allProducts, watchedProductIds, 5
            );

            for (CollaborativeFilteringRecommender.ScoredProduct sp : cfResults) {
                if (sp.getScore() >= settings.getSimilarityThreshold()) {
                    boolean inWl = watchlistedProductIds.contains(sp.getProduct().getId());
                    boolean isWd = watchedProductIds.contains(sp.getProduct().getId());
                    finalResults.add(toDto(sp.getProduct(), sp.getScore(), sp.getMatchReason(), "COLLABORATIVE", inWl, isWd));
                }
            }

            // Fallback if CF has sparse neighbors
            if (finalResults.size() < settings.getTopKRecommendations()) {
                List<ContentBasedRecommender.ScoredProduct> fallback = contentBasedRecommender.recommend(
                        preference, userWatchlist, userInteractions, allProducts, watchedProductIds
                );
                for (ContentBasedRecommender.ScoredProduct sp : fallback) {
                    if (finalResults.stream().noneMatch(r -> r.getProductId().equals(sp.getProduct().getId()))) {
                        boolean inWl = watchlistedProductIds.contains(sp.getProduct().getId());
                        boolean isWd = watchedProductIds.contains(sp.getProduct().getId());
                        finalResults.add(toDto(sp.getProduct(), sp.getScore(), sp.getMatchReason(), "CONTENT_BASED", inWl, isWd));
                    }
                    if (finalResults.size() >= settings.getTopKRecommendations()) break;
                }
            }
        } else {
            // HYBRID Recommendation Mode: Blends Content-Based, Watchlist Anchoring & Collaborative Filtering
            List<ContentBasedRecommender.ScoredProduct> cbResults = contentBasedRecommender.recommend(
                    preference, userWatchlist, userInteractions, allProducts, watchedProductIds
            );
            Map<Long, ContentBasedRecommender.ScoredProduct> cbMap = new HashMap<>();
            for (ContentBasedRecommender.ScoredProduct sp : cbResults) {
                cbMap.put(sp.getProduct().getId(), sp);
            }

            List<Interaction> allInteractions = interactionRepository.findAll();
            List<CollaborativeFilteringRecommender.ScoredProduct> cfResults = collaborativeFilteringRecommender.recommend(
                    userId, allInteractions, allProducts, watchedProductIds, 5
            );
            Map<Long, CollaborativeFilteringRecommender.ScoredProduct> cfMap = new HashMap<>();
            for (CollaborativeFilteringRecommender.ScoredProduct sp : cfResults) {
                cfMap.put(sp.getProduct().getId(), sp);
            }

            double wCb = settings.getContentWeight() != null ? settings.getContentWeight() : 0.5;
            double wCf = settings.getCollaborativeWeight() != null ? settings.getCollaborativeWeight() : 0.5;
            double weightSum = wCb + wCf;
            if (weightSum > 0) {
                wCb /= weightSum;
                wCf /= weightSum;
            }

            Set<Long> candidateIds = new HashSet<>();
            candidateIds.addAll(cbMap.keySet());
            candidateIds.addAll(cfMap.keySet());

            Map<Long, Product> productMap = allProducts.stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));

            for (Long pid : candidateIds) {
                Product product = productMap.get(pid);
                if (product == null) continue;

                double cbScore = cbMap.containsKey(pid) ? cbMap.get(pid).getScore() : 0.0;
                double cfScore = cfMap.containsKey(pid) ? cfMap.get(pid).getScore() : 0.0;

                double hybridScore;
                String reason;

                if (cfScore > 0 && cbScore > 0) {
                    hybridScore = (wCb * cbScore) + (wCf * cfScore);
                    reason = "AI Hybrid Pick: " + cbMap.get(pid).getMatchReason() + " + endorsed by viewers";
                } else if (cfScore > 0) {
                    hybridScore = cfScore * 0.9;
                    reason = cfMap.get(pid).getMatchReason();
                } else {
                    hybridScore = cbScore * 0.92;
                    reason = cbMap.get(pid).getMatchReason();
                }

                if (hybridScore >= settings.getSimilarityThreshold()) {
                    boolean inWl = watchlistedProductIds.contains(product.getId());
                    boolean isWd = watchedProductIds.contains(product.getId());
                    finalResults.add(toDto(product, hybridScore, reason, "HYBRID", inWl, isWd));
                }
            }
        }

        // Sort descending by match score
        finalResults.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));

        // Limit to requested limit (at least 6, default 35 for sliding columns)
        int effectiveLimit = limitRequested > 0 ? limitRequested : (settings.getTopKRecommendations() != null ? settings.getTopKRecommendations() : 35);
        if (finalResults.size() > effectiveLimit) {
            finalResults = new ArrayList<>(finalResults.subList(0, effectiveLimit));
        }

        // Log recommendations for analysis
        for (RecommendationResponseDto dto : finalResults) {
            Product p = productRepository.findById(dto.getProductId()).orElse(null);
            if (p != null) {
                RecommendationLog log = new RecommendationLog(
                        user, p, dto.getMatchScore() / 100.0, settings.getAlgorithmMode(), dto.getReason()
                );
                logRepository.save(log);
            }
        }

        return finalResults;
    }

    private RecommendationResponseDto toDto(Product product, double rawScore, String reason, String algorithm,
                                            boolean inWatchlist, boolean isWatched) {
        double matchPercent = Math.round(Math.min(99.0, Math.max(50.0, rawScore * 100.0)) * 10.0) / 10.0;
        return new RecommendationResponseDto(
                product.getId(),
                product.getTitle(),
                product.getMediaType().name(),
                product.getCategory(),
                product.getGenres(),
                product.getDirector(),
                product.getCast(),
                product.getReleaseYear(),
                product.getEra(),
                product.getCountry(),
                product.getLanguage(),
                product.getDuration(),
                product.getDescription(),
                product.getPrice(),
                product.getRating(),
                product.getImageUrl(),
                matchPercent,
                reason,
                algorithm,
                inWatchlist,
                isWatched,
                product.getImdbId(),
                product.getImdbUrl()
        );
    }
}
