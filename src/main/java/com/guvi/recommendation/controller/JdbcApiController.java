package com.guvi.recommendation.controller;

import com.guvi.recommendation.concurrency.RecommendationMetricsRegistry;
import com.guvi.recommendation.jdbc.JdbcConnectionManager;
import com.guvi.recommendation.jdbc.JdbcMediaDao;
import com.guvi.recommendation.jdbc.JdbcUserDao;
import com.guvi.recommendation.model.MediaType;
import com.guvi.recommendation.model.Product;
import com.guvi.recommendation.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.*;

/**
 * Controller exposing dedicated endpoints for testing and verifying:
 * 1. Raw JDBC Database Connectivity (java.sql.Connection, DatabaseMetaData, ResultSetMetaData).
 * 2. Classes for Database Operations (JdbcMediaDao, JdbcUserDao) with Batch operations.
 * 3. JDBC Transactions with Savepoint demarcation and partial rollback.
 * 4. Multithreading & Synchronization live telemetry.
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
     * Discovers database schema and ResultSetMetaData column definitions.
     */
    @GetMapping("/metadata")
    public ResponseEntity<Map<String, Object>> getDatabaseMetadata() throws SQLException {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("databaseHealth", connectionManager.getDatabaseHealthAndMetadata());
        response.put("catalogTables", connectionManager.getCatalogTableNames());
        response.put("mediaItemsResultSetMetaData", jdbcMediaDao.inspectMediaTableColumns());
        response.put("usersResultSetMetaData", jdbcUserDao.inspectUserTableColumns());
        return ResponseEntity.ok(response);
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
     * Demonstrates pure JDBC PreparedStatement.addBatch() and executeBatch().
     */
    @PostMapping("/batch-demo")
    public ResponseEntity<Map<String, Object>> testBatchInsert() {
        Product p1 = new Product("Batch Demo Film 1", "MOVIE", "Sci-Fi", 8.4, 2024, "USA", "English", 115, "tt99001", "", "", "Batch Director", "Cast A");
        Product p2 = new Product("Batch Demo Film 2", "MOVIE", "Action", 8.2, 2024, "UK", "English", 120, "tt99002", "", "", "Batch Director", "Cast B");

        int[] updateCounts = jdbcMediaDao.saveBatch(Arrays.asList(p1, p2));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("batchSize", updateCounts.length);
        response.put("updateCounts", updateCounts);
        response.put("newTotalCount", jdbcMediaDao.count());
        return ResponseEntity.ok(response);
    }

    /**
     * Demonstrates JDBC Transaction Savepoint with partial rollback.
     */
    @PostMapping("/savepoint-demo")
    public ResponseEntity<Map<String, Object>> testSavepoint() {
        Product valid = new Product("Savepoint Valid Film", "MOVIE", "Drama", 8.9, 2023, "USA", "English", 130, "tt99003", "", "", "Valid Director", "Valid Cast");
        Product faulty = new Product("FAULTY_TRIGGER", "MOVIE", "Drama", 8.0, 2023, "USA", "English", 100, "tt99004", "", "", "Faulty", "Faulty");

        boolean success = jdbcMediaDao.demonstrateTransactionSavepoint(valid, faulty);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "SUCCESS");
        response.put("savepointExecuted", success);
        response.put("message", "Primary item saved; faulty item triggered rollback to Savepoint. Transaction committed cleanly.");
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves real-time multithreading and synchronization concurrency telemetry.
     */
    @GetMapping("/concurrency")
    public ResponseEntity<Map<String, Object>> getConcurrencyMetrics() {
        return ResponseEntity.ok(metricsRegistry.getConcurrencySnapshot());
    }
}
