package com.guvi.recommendation.concurrency;

import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.strategy.CollaborativeFilteringStrategy;
import com.guvi.recommendation.strategy.ContentBasedStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.*;

/**
 * Multithreading & Concurrency Core:
 * Executes Content-Based and Collaborative recommendation pipelines concurrently in parallel worker threads
 * using ExecutorService, ThreadPool, and CompletableFuture.
 */
@Service
public class AsyncRecommendationEngine {

    private static final Logger log = LoggerFactory.getLogger(AsyncRecommendationEngine.class);

    private final ContentBasedStrategy contentStrategy;
    private final CollaborativeFilteringStrategy collabStrategy;
    private final RecommendationMetricsRegistry metricsRegistry;
    private final ExecutorService executorService;

    public AsyncRecommendationEngine(ContentBasedStrategy contentStrategy,
                                     CollaborativeFilteringStrategy collabStrategy,
                                     RecommendationMetricsRegistry metricsRegistry) {
        this.contentStrategy = contentStrategy;
        this.collabStrategy = collabStrategy;
        this.metricsRegistry = metricsRegistry;

        // Custom ThreadPool with named worker threads
        this.executorService = Executors.newFixedThreadPool(4, new ThreadFactory() {
            private int counter = 1;
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "CineWreck-Worker-" + (counter++));
                t.setDaemon(true);
                return t;
            }
        });
    }

    /**
     * Multithreaded execution:
     * Dispatches Content-Based and Collaborative Filtering computations to separate threads simultaneously,
     * then joins and blends the results.
     */
    public List<RecommendationResponseDto> computeHybridConcurrently(Long userId, int limit) {
        metricsRegistry.incrementActiveRequests();
        long startTime = System.currentTimeMillis();

        try {
            // Thread A: Compute Content-Based recommendations asynchronously
            CompletableFuture<List<RecommendationResponseDto>> contentFuture = CompletableFuture.supplyAsync(() -> {
                log.info("[Thread: {}] Running Content-Based scoring for userId: {}", Thread.currentThread().getName(), userId);
                return contentStrategy.recommend(userId, limit);
            }, executorService);

            // Thread B: Compute Collaborative Filtering recommendations asynchronously
            CompletableFuture<List<RecommendationResponseDto>> collabFuture = CompletableFuture.supplyAsync(() -> {
                log.info("[Thread: {}] Running Collaborative Filtering scoring for userId: {}", Thread.currentThread().getName(), userId);
                return collabStrategy.recommend(userId, limit);
            }, executorService);

            // Wait for both concurrent threads to complete
            CompletableFuture.allOf(contentFuture, collabFuture).join();

            List<RecommendationResponseDto> contentList = contentFuture.get(3, TimeUnit.SECONDS);
            List<RecommendationResponseDto> collabList = collabFuture.get(3, TimeUnit.SECONDS);

            // Merge & blend results polymorphically
            Map<Long, RecommendationResponseDto> combinedMap = new LinkedHashMap<>();
            for (RecommendationResponseDto dto : contentList) {
                combinedMap.put(dto.getProductId(), dto);
            }
            for (RecommendationResponseDto dto : collabList) {
                if (!combinedMap.containsKey(dto.getProductId())) {
                    combinedMap.put(dto.getProductId(), dto);
                }
            }

            List<RecommendationResponseDto> results = new ArrayList<>(combinedMap.values());
            results.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));

            long duration = System.currentTimeMillis() - startTime;
            metricsRegistry.recordCompletedComputation(duration);

            if (results.size() > limit) {
                return results.subList(0, limit);
            }
            return results;

        } catch (Exception e) {
            log.error("Error during concurrent recommendation computation: {}", e.getMessage(), e);
            // Fallback to synchronous content strategy
            return contentStrategy.recommend(userId, limit);
        } finally {
            metricsRegistry.decrementActiveRequests();
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
    }
}
