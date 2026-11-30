package com.guvi.recommendation.model;

/**
 * Modern Core Java Record (Java 16+):
 * Immutable scoring carrier representing algorithm recommendation breakdown.
 */
public record RecommendationScoreRecord(
        Long mediaId,
        String title,
        double matchScore,
        String recommendationReason,
        String engineType
) {
    public RecommendationScoreRecord {
        if (mediaId == null) {
            throw new IllegalArgumentException("Media ID cannot be null.");
        }
        if (matchScore < 0.0 || matchScore > 1.0) {
            throw new IllegalArgumentException("Match score must be between 0.0 and 1.0.");
        }
        if (title == null || title.isBlank()) {
            title = "Untitled Media";
        }
        if (engineType == null || engineType.isBlank()) {
            engineType = "HYBRID";
        }
    }

    /**
     * Formats match percentage string (e.g. "94.5% Match").
     */
    public String formattedPercentage() {
        return String.format("%.1f%% Match", matchScore * 100);
    }
}
