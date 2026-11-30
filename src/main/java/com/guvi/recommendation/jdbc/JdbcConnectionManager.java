package com.guvi.recommendation.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.util.*;

/**
 * Database Connectivity (JDBC) Core:
 * Manages raw JDBC database connections, connection pooling, metadata discovery,
 * and transaction demarcation with Savepoint support.
 * Uses pure java.sql.Connection, java.sql.Savepoint, and javax.sql.DataSource.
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
     * Tests JDBC Connectivity and returns comprehensive database metadata.
     */
    public Map<String, Object> getDatabaseHealthAndMetadata() throws SQLException {
        try (Connection conn = getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("status", "UP");
            info.put("databaseProductName", metaData.getDatabaseProductName());
            info.put("databaseProductVersion", metaData.getDatabaseProductVersion());
            info.put("driverName", metaData.getDriverName());
            info.put("driverVersion", metaData.getDriverVersion());
            info.put("jdbcUrl", metaData.getURL());
            info.put("userName", metaData.getUserName());
            info.put("readOnly", conn.isReadOnly());
            info.put("autoCommit", conn.getAutoCommit());
            info.put("supportsTransactions", metaData.supportsTransactions());
            info.put("supportsSavepoints", metaData.supportsSavepoints());
            info.put("supportsBatchUpdates", metaData.supportsBatchUpdates());
            info.put("catalogTables", getCatalogTableNames(conn));
            return info;
        }
    }

    /**
     * Discovers user tables in the catalog using DatabaseMetaData.
     */
    public List<String> getCatalogTableNames() throws SQLException {
        try (Connection conn = getConnection()) {
            return getCatalogTableNames(conn);
        }
    }

    private List<String> getCatalogTableNames(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        DatabaseMetaData metaData = conn.getMetaData();
        try (ResultSet rs = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                tables.add(tableName);
            }
        }
        return tables;
    }

    /**
     * Discovers column metadata for a given table name via DatabaseMetaData.
     */
    public List<Map<String, Object>> getTableColumnInfo(String tableName) throws SQLException {
        List<Map<String, Object>> columns = new ArrayList<>();
        try (Connection conn = getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getColumns(null, null, tableName.toUpperCase(), "%")) {
                while (rs.next()) {
                    Map<String, Object> col = new LinkedHashMap<>();
                    col.put("columnName", rs.getString("COLUMN_NAME"));
                    col.put("typeName", rs.getString("TYPE_NAME"));
                    col.put("columnSize", rs.getInt("COLUMN_SIZE"));
                    col.put("isNullable", rs.getString("IS_NULLABLE"));
                    columns.add(col);
                }
            }
        }
        return columns;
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

    /**
     * Executes a transaction with Savepoint support, allowing partial rollbacks.
     */
    public void executeWithSavepoint(SavepointTransactionCallback callback) throws SQLException {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            callback.doInTransactionWithSavepoint(conn);

            conn.commit();
            log.info("JDBC Transaction with Savepoints committed successfully.");
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    log.warn("JDBC Transaction rolled back completely due to error: {}", e.getMessage());
                } catch (SQLException rollbackEx) {
                    log.error("Failed to rollback transaction", rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    log.warn("Error restoring auto-commit or closing connection", closeEx);
                }
            }
        }
    }

    /**
     * Helper to create a named Savepoint on an active JDBC Connection.
     */
    public Savepoint createSavepoint(Connection conn, String name) throws SQLException {
        return conn.setSavepoint(name);
    }

    /**
     * Helper to rollback to a previously established Savepoint.
     */
    public void rollbackToSavepoint(Connection conn, Savepoint savepoint) throws SQLException {
        conn.rollback(savepoint);
        log.info("Rolled back to savepoint: {}", savepoint);
    }

    /**
     * Helper to release a Savepoint.
     */
    public void releaseSavepoint(Connection conn, Savepoint savepoint) throws SQLException {
        conn.releaseSavepoint(savepoint);
    }

    @FunctionalInterface
    public interface TransactionCallback {
        void doInTransaction(Connection connection) throws SQLException;
    }

    @FunctionalInterface
    public interface SavepointTransactionCallback {
        void doInTransactionWithSavepoint(Connection connection) throws SQLException;
    }
}
