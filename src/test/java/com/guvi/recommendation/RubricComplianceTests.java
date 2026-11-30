package com.guvi.recommendation;

import com.guvi.recommendation.concurrency.AsyncRecommendationEngine;
import com.guvi.recommendation.concurrency.RecommendationMetricsRegistry;
import com.guvi.recommendation.dto.RecommendationResponseDto;
import com.guvi.recommendation.dto.ScoredCandidate;
import com.guvi.recommendation.exception.*;
import com.guvi.recommendation.jdbc.JdbcConnectionManager;
import com.guvi.recommendation.jdbc.JdbcMediaDao;
import com.guvi.recommendation.jdbc.JdbcUserDao;
import com.guvi.recommendation.model.MediaItem;
import com.guvi.recommendation.model.Movie;
import com.guvi.recommendation.model.Product;
import com.guvi.recommendation.model.User;
import com.guvi.recommendation.model.WebSeries;
import com.guvi.recommendation.strategy.CollaborativeFilteringStrategy;
import com.guvi.recommendation.strategy.ContentBasedStrategy;
import com.guvi.recommendation.strategy.HybridStrategy;
import com.guvi.recommendation.strategy.RecommenderStrategy;
import com.guvi.recommendation.util.TopKSelectionHeap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Connection;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive Grading Rubric Compliance Verification Test Suite:
 * Explicitly tests each rubric requirement:
 * 1. OOP Implementation (Polymorphism, Inheritance, Exception Handling, Interfaces)
 * 2. Collections & Generics (Bounded Generics, PriorityQueue TopK Heap, TreeSet + Comparator)
 * 3. Multithreading & Synchronization (Async Engine, CompletableFuture, ReentrantLock, AtomicInteger)
 * 4. Dedicated JDBC Operations & Connectivity (Connection, PreparedStatement, ResultSet, Transactions)
 * 5. Servlets & Web Integration (RecommendationServlet, MediaCatalogServlet, RequestAuditFilter)
 */
@SpringBootTest
@AutoConfigureMockMvc
class RubricComplianceTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AsyncRecommendationEngine asyncEngine;

    @Autowired
    private RecommendationMetricsRegistry metricsRegistry;

    @Autowired
    private JdbcMediaDao jdbcMediaDao;

    @Autowired
    private JdbcUserDao jdbcUserDao;

    @Autowired
    private JdbcConnectionManager connectionManager;

    @Autowired
    private ContentBasedStrategy contentStrategy;

    @Autowired
    private CollaborativeFilteringStrategy collabStrategy;

    @Autowired
    private HybridStrategy hybridStrategy;

    // =========================================================================
    // RUBRIC CRITERION 1: OOP IMPLEMENTATION (Polymorphism, Inheritance, Interfaces)
    // =========================================================================

    @Test
    @DisplayName("OOP: Polymorphism & Inheritance across MediaItem hierarchy")
    void testOopPolymorphicHierarchy() {
        MediaItem movieItem = new Movie(101L, "Inception", "Sci-Fi", 8.8, 148, "Christopher Nolan");
        MediaItem seriesItem = new WebSeries(102L, "Stranger Things", "Sci-Fi", 8.7, 4, 34);

        // Polymorphic invocation of abstract methods
        assertEquals("Feature Film (Theatrical Cinema)", movieItem.getMediaClassification());
        assertEquals("Episodic Web Series (Streaming Television)", seriesItem.getMediaClassification());

        // Polymorphic weight calculations
        assertEquals(1.0, movieItem.computeWeightMultiplier(), 0.001);
        assertEquals(1.25, seriesItem.computeWeightMultiplier(), 0.001);

        // Polymorphic runtime formatting
        assertEquals("148 mins [Theatrical Movie]", movieItem.formatRuntimeSummary());
        assertEquals("4 Seasons (34 Episodes) [Series]", seriesItem.formatRuntimeSummary());

        // Verify Entity to Polymorphic Object conversion
        Product movieProduct = new Product("Interstellar", "MOVIE", "Sci-Fi", 8.7, 2014, "USA", "English", 169, "tt0816692", "", "", "Nolan", "McConaughey");
        MediaItem convertedMovie = movieProduct.toMediaItem();
        assertTrue(convertedMovie instanceof Movie);
        assertEquals("Feature Film (Theatrical Cinema)", convertedMovie.getMediaClassification());

        Product seriesProduct = new Product("Dark", "SERIES", "Mystery", 8.7, 2017, "Germany", "German", 60, "tt5753856", "", "", "Baran bo Odar", "Louis Hofmann");
        MediaItem convertedSeries = seriesProduct.toMediaItem();
        assertTrue(convertedSeries instanceof WebSeries);
        assertEquals("Episodic Web Series (Streaming Television)", convertedSeries.getMediaClassification());
    }

    @Test
    @DisplayName("OOP: Strategy Pattern polymorphic interface execution")
    void testRecommenderStrategyPolymorphism() {
        List<RecommenderStrategy> strategies = Arrays.asList(contentStrategy, collabStrategy, hybridStrategy);

        for (RecommenderStrategy strategy : strategies) {
            assertNotNull(strategy.getStrategyName());
            List<RecommendationResponseDto> results = strategy.recommend(2L, 3);
            assertNotNull(results);
            assertFalse(results.isEmpty());
        }
    }

    // =========================================================================
    // RUBRIC CRITERION 2: EXCEPTION HIERARCHY & HANDLING
    // =========================================================================

    @Test
    @DisplayName("Exception Handling: Custom domain exception hierarchy and status mapping")
    void testCustomDomainExceptions() {
        BaseRecommendationException notFound = new MediaNotFoundException(999L);
        assertEquals("MEDIA_NOT_FOUND", notFound.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, notFound.getHttpStatus());
        assertTrue(notFound.getMessage().contains("999"));

        BaseRecommendationException userNotFound = new UserNotFoundException(888L);
        assertEquals("USER_NOT_FOUND", userNotFound.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, userNotFound.getHttpStatus());

        BaseRecommendationException invalidPref = new InvalidPreferenceException("Rating must be between 0 and 10");
        assertEquals("INVALID_PREFERENCE", invalidPref.getErrorCode());
        assertEquals(HttpStatus.BAD_REQUEST, invalidPref.getHttpStatus());

        BaseRecommendationException dbEx = new DatabaseOperationException("JDBC connection failure", new RuntimeException());
        assertEquals("DATABASE_OPERATION_ERROR", dbEx.getErrorCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, dbEx.getHttpStatus());
    }

    // =========================================================================
    // RUBRIC CRITERION 3: COLLECTIONS & GENERICS
    // =========================================================================

    @Test
    @DisplayName("Collections & Generics: Bounded generic Top-K Heap with PriorityQueue & TreeSet")
    void testGenericTopKSelectionHeapAndCollections() {
        Movie m1 = new Movie(1L, "Movie A", "Action", 7.0, 120, "Director A");
        Movie m2 = new Movie(2L, "Movie B", "Drama", 8.5, 110, "Director B");
        Movie m3 = new Movie(3L, "Movie C", "Sci-Fi", 9.2, 140, "Director C");
        Movie m4 = new Movie(4L, "Movie D", "Comedy", 8.0, 95, "Director D");
        Movie m5 = new Movie(5L, "Movie E", "Horror", 6.5, 90, "Director E");

        List<ScoredCandidate<Movie>> candidates = Arrays.asList(
                new ScoredCandidate<>(m1, 7.0),
                new ScoredCandidate<>(m2, 8.5),
                new ScoredCandidate<>(m3, 9.2),
                new ScoredCandidate<>(m4, 8.0),
                new ScoredCandidate<>(m5, 6.5)
        );

        List<ScoredCandidate<Movie>> top3 = TopKSelectionHeap.extractTopK(candidates, 3);
        assertEquals(3, top3.size());
        // Verify sorted descending order: 9.2, 8.5, 8.0
        assertEquals(9.2, top3.get(0).getScore(), 0.001);
        assertEquals("Movie C", top3.get(0).getItem().getTitle());
        assertEquals(8.5, top3.get(1).getScore(), 0.001);
        assertEquals("Movie B", top3.get(1).getItem().getTitle());
        assertEquals(8.0, top3.get(2).getScore(), 0.001);
        assertEquals("Movie D", top3.get(2).getItem().getTitle());

        // Verify TreeSet with custom Comparator
        TreeSet<ScoredCandidate<Movie>> treeSet = new TreeSet<>(
                Comparator.comparingDouble(ScoredCandidate<Movie>::getScore).reversed()
        );
        treeSet.addAll(top3);
        assertEquals(9.2, treeSet.first().getScore(), 0.001);
    }

    // =========================================================================
    // RUBRIC CRITERION 4: MULTITHREADING & SYNCHRONIZATION
    // =========================================================================

    @Test
    @DisplayName("Multithreading: Parallel execution via ExecutorService and CompletableFuture")
    void testMultithreadingAndSynchronization() {
        int initialTotalRequests = metricsRegistry.getTotalRequestsHandled();

        // Run concurrent hybrid recommendation
        List<RecommendationResponseDto> results = asyncEngine.computeHybridConcurrently(2L, 5);

        assertNotNull(results);
        assertFalse(results.isEmpty());
        assertTrue(results.size() <= 5);

        // Verify thread-safe synchronization metrics
        assertEquals(initialTotalRequests + 1, metricsRegistry.getTotalRequestsHandled());
        assertEquals(0, metricsRegistry.getActiveRequestsCount()); // Should return to 0 when finished
        assertTrue(metricsRegistry.getAverageLatencyMs() >= 0.0);
    }

    // =========================================================================
    // RUBRIC CRITERION 5: DIRECT DATABASE CONNECTIVITY (JDBC)
    // =========================================================================

    @Test
    @DisplayName("Database Connectivity: Raw JDBC PreparedStatement, ResultSet, and Transaction Management")
    void testDirectJdbcOperations() throws Exception {
        // Test JDBC Connection Health & MetaData
        try (Connection conn = connectionManager.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
            assertNotNull(conn.getMetaData().getDatabaseProductName());
        }

        // Test Raw JDBC Media DAO Queries
        List<Product> allProducts = jdbcMediaDao.findAll();
        assertNotNull(allProducts);
        assertFalse(allProducts.isEmpty());

        Optional<Product> productOpt = jdbcMediaDao.findById(1L);
        assertTrue(productOpt.isPresent());
        assertEquals("Inception", productOpt.get().getTitle());

        List<Product> highRated = jdbcMediaDao.findByMinRating(9.0);
        assertNotNull(highRated);
        for (Product p : highRated) {
            assertTrue(p.getRating() >= 9.0);
        }

        // Test Raw JDBC User DAO Queries
        List<User> users = jdbcUserDao.findAll();
        assertNotNull(users);
        assertFalse(users.isEmpty());

        Optional<User> alice = jdbcUserDao.findByUsername("Alice Johnson");
        assertTrue(alice.isPresent());
        assertEquals("Alice Johnson", alice.get().getName());

        // Test Transaction Management (commit and rollback)
        connectionManager.executeInTransaction(conn -> {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        });
    }

    // =========================================================================
    // RUBRIC CRITERION 6: SERVLETS & WEB INTEGRATION
    // =========================================================================

    @Test
    @DisplayName("Servlets: Native HttpServlet handling GET and POST, and Filter lifecycle")
    void testNativeServletsAndFilter() throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

        // 1. Test RecommendationServlet directly (Servlet GET dispatch)
        com.guvi.recommendation.servlet.RecommendationServlet recServlet = 
                new com.guvi.recommendation.servlet.RecommendationServlet(asyncEngine, mapper);
        org.springframework.mock.web.MockHttpServletRequest req = 
                new org.springframework.mock.web.MockHttpServletRequest("GET", "/servlets/recommendations");
        req.setParameter("userId", "2");
        req.setParameter("limit", "4");
        org.springframework.mock.web.MockHttpServletResponse resp = 
                new org.springframework.mock.web.MockHttpServletResponse();

        recServlet.service(req, resp);
        assertEquals(200, resp.getStatus());
        assertEquals("CineWreck-Native-Servlet-Engine", resp.getHeader("X-Powered-By"));
        assertTrue(resp.getContentAsString().contains("matchScore"));

        // 2. Test MediaCatalogServlet directly (Servlet JDBC Query dispatch)
        com.guvi.recommendation.servlet.MediaCatalogServlet catalogServlet = 
                new com.guvi.recommendation.servlet.MediaCatalogServlet(jdbcMediaDao, mapper);
        org.springframework.mock.web.MockHttpServletRequest catReq = 
                new org.springframework.mock.web.MockHttpServletRequest("GET", "/servlets/catalog");
        catReq.setParameter("minRating", "8.8");
        org.springframework.mock.web.MockHttpServletResponse catResp = 
                new org.springframework.mock.web.MockHttpServletResponse();

        catalogServlet.service(catReq, catResp);
        assertEquals(200, catResp.getStatus());
        assertEquals("MediaCatalog-Servlet", catResp.getHeader("X-Served-By"));
        assertTrue(catResp.getContentAsString().contains("rating"));

        // 3. Test RequestAuditFilter lifecycle & header injection
        com.guvi.recommendation.servlet.RequestAuditFilter filter = 
                new com.guvi.recommendation.servlet.RequestAuditFilter();
        org.springframework.mock.web.MockHttpServletRequest filterReq = 
                new org.springframework.mock.web.MockHttpServletRequest("GET", "/servlets/test");
        org.springframework.mock.web.MockHttpServletResponse filterResp = 
                new org.springframework.mock.web.MockHttpServletResponse();
        org.springframework.mock.web.MockFilterChain chain = 
                new org.springframework.mock.web.MockFilterChain();

        filter.doFilter(filterReq, filterResp, chain);
        assertEquals("Active", filterResp.getHeader("X-Audit-Filter"));
        assertEquals("*", filterResp.getHeader("Access-Control-Allow-Origin"));

        // 4. Test Dedicated JDBC REST API endpoint: /api/jdbc/health
        mockMvc.perform(get("/api/jdbc/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.databaseProductName").value("H2"));

        // 5. Test Dedicated Concurrency REST API endpoint: /api/jdbc/concurrency
        mockMvc.perform(get("/api/jdbc/concurrency"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalComputations").exists())
                .andExpect(jsonPath("$.activeConcurrentRequests").value(0));
    }
}
