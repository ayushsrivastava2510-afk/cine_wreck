package com.guvi.recommendation.util;

import com.guvi.recommendation.dto.ScoredCandidate;
import com.guvi.recommendation.model.MediaItem;

import java.util.*;

/**
 * Utility for selecting the top-K scored candidates in O(N log K) time using a min-heap.
 */
public class TopKSelectionHeap {

    public static <T extends MediaItem> List<ScoredCandidate<T>> extractTopK(
            Collection<? extends ScoredCandidate<T>> candidates, int k) {
        if (candidates == null || candidates.isEmpty() || k <= 0) {
            return Collections.emptyList();
        }

        // Keep a min-heap of size k so the lowest score is evicted as better candidates arrive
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
        result.sort(Comparator.comparingDouble((ScoredCandidate<T> sc) -> sc.getScore()).reversed()
                .thenComparing(sc -> sc.getItem().getTitle()));
        return result;
    }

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
