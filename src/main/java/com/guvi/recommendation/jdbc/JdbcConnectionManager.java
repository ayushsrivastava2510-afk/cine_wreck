package com.guvi.recommendation.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Database Connectivity (JDBC) Core:
 * Manages raw JDBC database connections, connection pooling, and transaction demarcation.
 * Uses java.sql.Connection and javax.sql.DataSource.
 */
@Component
public class JdbcConnectionManager {

    private static final Logger log = LoggerFactory.getLogger(JdbcConnectionManager.class);

    private final DataSource dataSource;

    public JdbcConnectionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Obtains a live JDBC Connection.
     *
     * @return java.sql.Connection instance
     * @throws SQLException on connection failure
     */
    public Connection getConnection() throws SQLException {
        Connection conn = dataSource.getConnection();
        if (conn == null || conn.isClosed()) {
            throw new SQLException("Failed to establish a valid JDBC Connection.");
        }
        return conn;
    }

    /**
     * Tests JDBC Connectivity and returns database metadata.
     */
    public Map<String, Object> getDatabaseHealthAndMetadata() throws SQLException {
        try (Connection conn = getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            Map<String, Object> info = new HashMap<>();
            info.put("status", "UP");
            info.put("databaseProductName", metaData.getDatabaseProductName());
            info.put("databaseProductVersion", metaData.getDatabaseProductVersion());
            info.put("driverName", metaData.getDriverName());
            info.put("driverVersion", metaData.getDriverVersion());
            info.put("jdbcUrl", metaData.getURL());
            info.put("userName", metaData.getUserName());
            info.put("readOnly", conn.isReadOnly());
            info.put("autoCommit", conn.getAutoCommit());
            return info;
        }
    }

    /**
     * Executes a transactional callback with explicit commit and rollback demarcation.
     */
    public void executeInTransaction(TransactionCallback callback) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Begin transaction

            callback.doInTransaction(conn);

            conn.commit(); // Commit on success
            log.info("JDBC Transaction committed successfully.");
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on failure
                    log.warn("JDBC Transaction rolled back due to error: {}", e.getMessage());
                } catch (SQLException rollbackEx) {
                    log.error("Failed to rollback JDBC transaction", rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    log.warn("Error closing JDBC connection", closeEx);
                }
            }
        }
    }

    @FunctionalInterface
    public interface TransactionCallback {
        void doInTransaction(Connection connection) throws SQLException;
    }
}
