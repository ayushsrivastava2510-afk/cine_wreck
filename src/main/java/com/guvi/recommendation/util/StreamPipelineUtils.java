package com.guvi.recommendation.util;

import com.guvi.recommendation.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Stream-based grouping, partitioning, and summary helpers for media items and recommendations.
 */
public class StreamPipelineUtils {

    public static <T extends MediaItem> Map<String, List<T>> groupMediaByCategory(
            Collection<? extends T> items) {
        if (items == null) {
            return Collections.emptyMap();
        }
        return items.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getCategory() != null ? item.getCategory() : "Uncategorized"
                ));
    }

    public static <T extends MediaItem> Map<String, Double> computeAverageRatingByCategory(
            Collection<? extends T> items) {
        if (items == null) {
            return Collections.emptyMap();
        }
        return items.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getCategory() != null ? item.getCategory() : "Uncategorized",
                        Collectors.averagingDouble(item -> item.getRating() != null ? item.getRating() : 0.0)
                ));
    }

    public static <T extends MediaItem> Map<Boolean, List<T>> partitionMasterpieces(
            Collection<? extends T> items) {
        if (items == null) {
            return Collections.emptyMap();
        }
        return items.stream()
                .collect(Collectors.partitioningBy(MediaItem::isMasterpiece));
    }

    public static MediaCatalogStatsRecord computeCatalogStats(Collection<? extends Product> products) {
        if (products == null || products.isEmpty()) {
            return new MediaCatalogStatsRecord(0, 0.0, 0, 0, "None");
        }

        long total = products.size();
        double avgRating = products.stream()
                .mapToDouble(p -> p.getRating() != null ? p.getRating() : 0.0)
                .average()
                .orElse(0.0);

        long movies = products.stream()
                .filter(p -> p.getMediaType() == MediaType.MOVIE)
                .count();

        long series = products.stream()
                .filter(p -> p.getMediaType() == MediaType.WEB_SERIES)
                .count();

        // Find most frequent category using stream frequency map
        String topCategory = products.stream()
                .map(Product::getCategory)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("General");

        return new MediaCatalogStatsRecord(total, Math.round(avgRating * 100.0) / 100.0, movies, series, topCategory);
    }

    /**
     * Sorts and filters recommendation records using chained comparators.
     */
    public static List<RecommendationScoreRecord> filterAndRankRecommendations(
            List<RecommendationScoreRecord> records, double minScoreThreshold) {
        if (records == null) {
            return Collections.emptyList();
        }
        return records.stream()
                .filter(r -> r.matchScore() >= minScoreThreshold)
                .sorted(Comparator.comparingDouble(RecommendationScoreRecord::matchScore).reversed()
                        .thenComparing(RecommendationScoreRecord::title))
                .collect(Collectors.toList());
    }
}
