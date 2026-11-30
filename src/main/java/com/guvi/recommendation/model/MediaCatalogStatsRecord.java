package com.guvi.recommendation.model;

/**
 * Modern Core Java Record (Java 16+):
 * Aggregate catalog statistics snapshot.
 */
public record MediaCatalogStatsRecord(
        long totalItems,
        double averageRating,
        long movieCount,
        long seriesCount,
        String topCategory
) {
    public MediaCatalogStatsRecord {
        if (totalItems < 0 || movieCount < 0 || seriesCount < 0) {
            throw new IllegalArgumentException("Counts cannot be negative.");
        }
        if (topCategory == null || topCategory.isBlank()) {
            topCategory = "All";
        }
    }
}
