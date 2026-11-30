package com.guvi.recommendation.util;

import com.guvi.recommendation.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core Java 8+ Functional Programming & Stream API Utilities:
 * Demonstrates:
 * 1. Stream pipelines with map, filter, sorted, and flatMap operations.
 * 2. Method references (e.g. MediaItem::getCategory, Product::getRating).
 * 3. Grouping and Partitioning with multi-level Collectors (groupingBy, partitioningBy, averagingDouble).
 * 4. Bounded wildcards (<? extends MediaItem>, <? extends Product>).
 * 5. Generation of modern Java Records from stream aggregations.
 */
public class StreamPipelineUtils {

    /**
     * Groups media items by category using Stream API Collectors.groupingBy.
     */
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

    /**
     * Multi-level Stream Reduction:
     * Computes the average rating per category using groupingBy and averagingDouble.
     */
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

    /**
     * Partitions media items into Masterpieces (rating >= 8.5) and Standard media.
     * Uses Collectors.partitioningBy with method reference.
     */
    public static <T extends MediaItem> Map<Boolean, List<T>> partitionMasterpieces(
            Collection<? extends T> items) {
        if (items == null) {
            return Collections.emptyMap();
        }
        return items.stream()
                .collect(Collectors.partitioningBy(MediaItem::isMasterpiece));
    }

    /**
     * Stream reduction aggregating catalog products into an immutable MediaCatalogStatsRecord.
     */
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
