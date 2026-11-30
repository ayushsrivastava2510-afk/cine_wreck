package com.guvi.recommendation.model;

import java.util.List;

/**
 * Modern Core Java Record (Java 16+):
 * Immutable data carrier representing user taste DNA profile.
 * Features a compact constructor for input validation and encapsulation.
 */
public record TasteDnaRecord(
        Long userId,
        String primaryGenre,
        double averageRatingGiven,
        int totalInteractions,
        List<String> preferredKeywords
) {
    /**
     * Compact Constructor: Enforces domain integrity and immutability.
     */
    public TasteDnaRecord {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive and non-null.");
        }
        if (averageRatingGiven < 0.0 || averageRatingGiven > 10.0) {
            throw new IllegalArgumentException("Average rating must be between 0.0 and 10.0.");
        }
        // Defensive copy to guarantee deep immutability
        preferredKeywords = (preferredKeywords != null) ? List.copyOf(preferredKeywords) : List.of();
    }

    /**
     * Domain business helper method.
     */
    public boolean isAvidWatcher() {
        return totalInteractions >= 5;
    }
}
