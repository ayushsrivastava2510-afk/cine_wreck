package com.guvi.recommendation.dto;

import com.guvi.recommendation.model.MediaItem;

/**
 * Generic wrapper pairing a MediaItem with its computed recommendation score.
 */
public class ScoredCandidate<T extends MediaItem> implements Comparable<ScoredCandidate<T>> {

    private final T item;
    private final double score;
    private final String reason;

    public ScoredCandidate(T item, double score, String reason) {
        this.item = item;
        this.score = score;
        this.reason = reason;
    }

    public ScoredCandidate(T item, double score) {
        this(item, score, "Algorithmic match");
    }

    public T getItem() {
        return item;
    }

    public double getScore() {
        return score;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public int compareTo(ScoredCandidate<T> other) {
        // Natural ordering descending by score
        return Double.compare(other.score, this.score);
    }
}
