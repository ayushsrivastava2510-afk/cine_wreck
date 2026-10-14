package com.guvi.recommendation.controller;

import com.guvi.recommendation.concurrency.RecommendationMetricsRegistry;
import com.guvi.recommendation.jdbc.JdbcConnectionManager;
import com.guvi.recommendation.jdbc.JdbcMediaDao;
import com.guvi.recommendation.jdbc.JdbcUserDao;
import com.guvi.recommendation.model.Product;
import com.guvi.recommendation.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller exposing dedicated endpoints for testing and verifying:
 * 1. Raw JDBC Database Connectivity (java.sql.Connection, DatabaseMetaData).
 * 2. Classes for Database Operations (JdbcMediaDao, JdbcUserDao).
 * 3. Multithreading & Synchronization live telemetry.
 */
@RestController
@RequestMapping("/api/jdbc")
@CrossOrigin(origins = "*")
public class JdbcApiController {

    private final JdbcConnectionManager connectionManager;
    private final JdbcMediaDao jdbcMediaDao;
    private final JdbcUserDao jdbcUserDao;
    private final RecommendationMetricsRegistry metricsRegistry;

    public JdbcApiController(JdbcConnectionManager connectionManager,
                             JdbcMediaDao jdbcMediaDao,
                             JdbcUserDao jdbcUserDao,
                             RecommendationMetricsRegistry metricsRegistry) {
        this.connectionManager = connectionManager;
        this.jdbcMediaDao = jdbcMediaDao;
        this.jdbcUserDao = jdbcUserDao;
        this.metricsRegistry = metricsRegistry;
    }

    /**
     * Verifies raw JDBC database connectivity and metadata.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getJdbcHealth() throws SQLException {
        Map<String, Object> metadata = connectionManager.getDatabaseHealthAndMetadata();
        metadata.put("totalMediaCountInJdbc", jdbcMediaDao.count());
        metadata.put("totalUsersCountInJdbc", jdbcUserDao.count());
        return ResponseEntity.ok(metadata);
    }

    /**
     * Retrieves media items directly using raw JDBC PreparedStatement and ResultSet.
     */
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProductsViaJdbc(
            @RequestParam(required = false) Double minRating) {
        if (minRating != null && minRating > 0) {
            return ResponseEntity.ok(jdbcMediaDao.findByMinRating(minRating));
        }
        return ResponseEntity.ok(jdbcMediaDao.findAll());
    }

    /**
     * Retrieves users directly using raw JDBC DAO.
     */
    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsersViaJdbc() {
        return ResponseEntity.ok(jdbcUserDao.findAll());
    }

    /**
     * Retrieves real-time multithreading and synchronization concurrency telemetry.
     */
    @GetMapping("/concurrency")
    public ResponseEntity<Map<String, Object>> getConcurrencyMetrics() {
        return ResponseEntity.ok(metricsRegistry.getConcurrencySnapshot());
    }
}
