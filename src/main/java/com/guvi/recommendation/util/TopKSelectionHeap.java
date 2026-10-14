package com.guvi.recommendation.util;

import com.guvi.recommendation.dto.ScoredCandidate;
import com.guvi.recommendation.model.MediaItem;

import java.util.*;

/**
 * Collections & Generics: Min-Heap for efficient Top-K selection using PriorityQueue and Generics.
 * Demonstrates Collection framework data structures (PriorityQueue, ArrayList, Comparator).
 */
public class TopKSelectionHeap {

    /**
     * Extracts top K scored candidates using an optimal O(N log K) min-heap.
     */
    public static <T extends MediaItem> List<ScoredCandidate<T>> extractTopK(
            Collection<ScoredCandidate<T>> candidates, int k) {
        if (candidates == null || candidates.isEmpty() || k <= 0) {
            return Collections.emptyList();
        }

        // Min-heap ordered ascending by score so smallest candidate is polled
        PriorityQueue<ScoredCandidate<T>> minHeap = new PriorityQueue<>(
                Comparator.comparingDouble(ScoredCandidate::getScore)
        );

        for (ScoredCandidate<T> candidate : candidates) {
            if (minHeap.size() < k) {
                minHeap.offer(candidate);
            } else if (candidate.getScore() > minHeap.peek().getScore()) {
                minHeap.poll();
                minHeap.offer(candidate);
            }
        }

        List<ScoredCandidate<T>> result = new ArrayList<>(minHeap);
        result.sort(Comparator.comparingDouble(ScoredCandidate<T>::getScore).reversed());
        return result;
    }
}
