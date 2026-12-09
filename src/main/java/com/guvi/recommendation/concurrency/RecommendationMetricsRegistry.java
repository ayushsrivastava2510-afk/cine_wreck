package com.guvi.recommendation.concurrency;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe registry tracking active requests, computation counts, and latency metrics.
 */
@Component
public class RecommendationMetricsRegistry {

    private final AtomicInteger activeRequests = new AtomicInteger(0);
    private final AtomicLong totalComputations = new AtomicLong(0);
    private final AtomicLong totalComputeTimeMs = new AtomicLong(0);

    private final Map<String, Long> userRequestCounters = new ConcurrentHashMap<>();
    private final ReentrantLock cacheUpdateLock = new ReentrantLock();

    private long lastComputationTimeMs = 0;

    public void incrementActiveRequests() {
        activeRequests.incrementAndGet();
    }

    public void decrementActiveRequests() {
        activeRequests.decrementAndGet();
    }

    public synchronized void recordCompletedComputation(long durationMs) {
        totalComputations.incrementAndGet();
        totalComputeTimeMs.addAndGet(durationMs);
        this.lastComputationTimeMs = durationMs;
    }

    public void recordUserAccessWithLock(String userKey) {
        cacheUpdateLock.lock();
        try {
            userRequestCounters.merge(userKey, 1L, Long::sum);
        } finally {
            cacheUpdateLock.unlock();
        }
    }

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
