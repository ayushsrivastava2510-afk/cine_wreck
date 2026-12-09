package com.guvi.recommendation.model;

import java.util.List;

/**
 * Immutable summary of a user's inferred taste preferences.
 */
public record TasteDnaRecord(
        Long userId,
        String primaryGenre,
        double averageRatingGiven,
        int totalInteractions,
        List<String> preferredKeywords
) {
    public TasteDnaRecord {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive and non-null.");
        }
        if (averageRatingGiven < 0.0 || averageRatingGiven > 10.0) {
            throw new IllegalArgumentException("Average rating must be between 0.0 and 10.0.");
        }
        preferredKeywords = (preferredKeywords != null) ? List.copyOf(preferredKeywords) : List.of();
    }

    /**
     * Domain business helper method.
     */
    public boolean isAvidWatcher() {
        return totalInteractions >= 5;
    }
}
