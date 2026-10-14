package com.guvi.recommendation.concurrency;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Multithreading & Synchronization Core:
 * Thread-safe metrics registry demonstrating:
 * 1. Synchronized blocks & methods for critical section mutual exclusion.
 * 2. ReentrantLock for explicit lock management.
 * 3. Atomic variables (AtomicInteger, AtomicLong) for lock-free atomic operations.
 * 4. ConcurrentHashMap for concurrent thread-safe caching.
 */
@Component
public class RecommendationMetricsRegistry {

    private final AtomicInteger activeRequests = new AtomicInteger(0);
    private final AtomicLong totalComputations = new AtomicLong(0);
    private final AtomicLong totalComputeTimeMs = new AtomicLong(0);

    // Concurrent thread-safe cache
    private final Map<String, Long> userRequestCounters = new ConcurrentHashMap<>();

    // ReentrantLock for fine-grained critical section protection
    private final ReentrantLock cacheUpdateLock = new ReentrantLock();

    private long lastComputationTimeMs = 0;

    /**
     * Lock-free increment using AtomicInteger.
     */
    public void incrementActiveRequests() {
        activeRequests.incrementAndGet();
    }

    /**
     * Lock-free decrement using AtomicInteger.
     */
    public void decrementActiveRequests() {
        activeRequests.decrementAndGet();
    }

    /**
     * Synchronized method: Ensures thread safety when recording computation metrics.
     */
    public synchronized void recordCompletedComputation(long durationMs) {
        totalComputations.incrementAndGet();
        totalComputeTimeMs.addAndGet(durationMs);
        this.lastComputationTimeMs = durationMs;
    }

    /**
     * Demonstrates ReentrantLock usage:
     * Acquires lock, updates cache, and releases lock safely in finally block.
     */
    public void recordUserAccessWithLock(String userKey) {
        cacheUpdateLock.lock();
        try {
            // Critical section guarded by ReentrantLock
            userRequestCounters.merge(userKey, 1L, Long::sum);
        } finally {
            cacheUpdateLock.unlock();
        }
    }

    /**
     * Synchronized block: Returns snapshot of current concurrency metrics.
     */
    public Map<String, Object> getConcurrencySnapshot() {
        synchronized (this) {
            Map<String, Object> snapshot = new ConcurrentHashMap<>();
            snapshot.put("activeConcurrentRequests", activeRequests.get());
            snapshot.put("totalComputations", totalComputations.get());
            snapshot.put("averageLatencyMs", totalComputations.get() > 0 ? (double) totalComputeTimeMs.get() / totalComputations.get() : 0.0);
            snapshot.put("lastComputationLatencyMs", lastComputationTimeMs);
            snapshot.put("userRequestCounts", userRequestCounters);
            return snapshot;
        }
    }

    public int getActiveRequests() {
        return activeRequests.get();
    }

    public int getActiveRequestsCount() {
        return activeRequests.get();
    }

    public long getTotalComputations() {
        return totalComputations.get();
    }

    public int getTotalRequestsHandled() {
        return (int) totalComputations.get();
    }

    public double getAverageLatencyMs() {
        long comps = totalComputations.get();
        return comps > 0 ? (double) totalComputeTimeMs.get() / comps : 0.0;
    }
}
