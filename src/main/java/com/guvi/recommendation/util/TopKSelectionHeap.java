package com.guvi.recommendation.util;

import com.guvi.recommendation.dto.ScoredCandidate;
import com.guvi.recommendation.model.MediaItem;

import java.util.*;

/**
 * Collections & Generics: Min-Heap for efficient Top-K selection using PriorityQueue and Generics.
 * Demonstrates Collection framework data structures (PriorityQueue, ArrayList, Comparator)
 * alongside PECS principle (Producer Extends, Consumer Super).
 */
public class TopKSelectionHeap {

    /**
     * Extracts top K scored candidates using an optimal O(N log K) min-heap.
     * Demonstrates bounded type parameter <T extends MediaItem> and wildcards.
     */
    public static <T extends MediaItem> List<ScoredCandidate<T>> extractTopK(
            Collection<? extends ScoredCandidate<T>> candidates, int k) {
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
        // Chained comparator with descending score order and title tie-breaker
        result.sort(Comparator.comparingDouble((ScoredCandidate<T> sc) -> sc.getScore()).reversed()
                .thenComparing(sc -> sc.getItem().getTitle()));
        return result;
    }

    /**
     * Highly generalized Top-K extractor using PECS:
     * - Collection<? extends E> (Producer Extends)
     * - Comparator<? super E> (Consumer Super)
     */
    public static <E> List<E> extractTopKCustom(
            Collection<? extends E> items, int k, Comparator<? super E> comparator) {
        if (items == null || items.isEmpty() || k <= 0) {
            return Collections.emptyList();
        }

        PriorityQueue<E> minHeap = new PriorityQueue<>(comparator);

        for (E item : items) {
            if (minHeap.size() < k) {
                minHeap.offer(item);
            } else if (comparator.compare(item, minHeap.peek()) > 0) {
                minHeap.poll();
                minHeap.offer(item);
            }
        }

        List<E> result = new ArrayList<>(minHeap);
        result.sort(comparator.reversed());
        return result;
    }
}
