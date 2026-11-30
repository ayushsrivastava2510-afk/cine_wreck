package com.guvi.recommendation.jdbc;

import com.guvi.recommendation.exception.DatabaseOperationException;
import com.guvi.recommendation.model.MediaType;
import com.guvi.recommendation.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

/**
 * Classes for Database Operations & JDBC Connectivity Core:
 * Directly implements GenericDatabaseOperations<Product, Long> using raw JDBC:
 * 1. Connection management via JdbcConnectionManager.
 * 2. Parameterized PreparedStatement to prevent SQL injection.
 * 3. Processing cursor rows using java.sql.ResultSet.
 * 4. Advanced Batch execution via PreparedStatement.addBatch() & executeBatch().
 * 5. Transaction Savepoints for partial rollback handling.
 * 6. ResultSetMetaData extraction for runtime schema discovery.
 * 7. Proper SQLException handling and resource cleanup (try-with-resources).
 */
@Repository
public class JdbcMediaDao implements GenericDatabaseOperations<Product, Long> {

    private static final Logger log = LoggerFactory.getLogger(JdbcMediaDao.class);
    private final JdbcConnectionManager connectionManager;

    public JdbcMediaDao(JdbcConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<Product> findById(Long id) {
        String sql = "SELECT id, title, media_type, category, director, release_year, era, country, language, duration, description, rating, image_url, imdb_id, imdb_url FROM media_items WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToProduct(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC query findById(" + id + ")", e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT id, title, media_type, category, director, release_year, era, country, language, duration, description, rating, image_url, imdb_id, imdb_url FROM media_items ORDER BY id ASC";
        List<Product> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.setFetchSize(50); // Cursor fetch optimization
            try (ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(mapRowToProduct(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC query findAll()", e);
        }
    }

    /**
     * Finds media items by minimum rating via PreparedStatement.
     */
    public List<Product> findByMinRating(double minRating) {
        String sql = "SELECT id, title, media_type, category, director, release_year, era, country, language, duration, description, rating, image_url, imdb_id, imdb_url FROM media_items WHERE rating >= ? ORDER BY rating DESC";
        List<Product> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, minRating);
            ps.setFetchSize(25);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToProduct(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC query findByMinRating(" + minRating + ")", e);
        }
    }

    @Override
    public Product save(Product product) {
        GenericDatabaseOperations.validateEntity(product);

        if (product.getId() == null) {
            // INSERT
            String sql = "INSERT INTO media_items (title, media_type, category, director, release_year, era, country, language, duration, description, rating, image_url, imdb_id, imdb_url, click_count, watchlist_count, purchase_count, rating_count, price) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 0, 50, 0.0)";

            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                populatePreparedStatement(ps, product);
                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        product.setId(generatedKeys.getLong(1));
                    }
                }
                return product;
            } catch (SQLException e) {
                throw new DatabaseOperationException("Error executing JDBC INSERT into media_items", e);
            }
        } else {
            // UPDATE
            String sql = "UPDATE media_items SET title = ?, media_type = ?, category = ?, director = ?, release_year = ?, era = ?, country = ?, language = ?, duration = ?, description = ?, rating = ?, image_url = ?, imdb_id = ?, imdb_url = ? WHERE id = ?";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                populatePreparedStatement(ps, product);
                ps.setLong(15, product.getId());
                ps.executeUpdate();
                return product;
            } catch (SQLException e) {
                throw new DatabaseOperationException("Error executing JDBC UPDATE on media_items ID " + product.getId(), e);
            }
        }
    }

    /**
     * JDBC Batch Processing:
     * Executes bulk insertion using PreparedStatement.addBatch() and executeBatch()
     * wrapped in a transaction demarcation.
     */
    @Override
    public int[] saveBatch(List<? extends Product> entities) {
        if (entities == null || entities.isEmpty()) {
            return new int[0];
        }

        String sql = "INSERT INTO media_items (title, media_type, category, director, release_year, era, country, language, duration, description, rating, image_url, imdb_id, imdb_url, click_count, watchlist_count, purchase_count, rating_count, price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 0, 50, 0.0)";

        Connection conn = null;
        try {
            conn = connectionManager.getConnection();
            conn.setAutoCommit(false); // Begin batch transaction

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Product product : entities) {
                    populatePreparedStatement(ps, product);
                    ps.addBatch();
                }

                int[] batchResults = ps.executeBatch();
                conn.commit(); // Commit batch atomically
                log.info("JDBC Batch insert completed for {} items.", batchResults.length);
                return batchResults;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    log.warn("JDBC Batch transaction rolled back due to error: {}", e.getMessage());
                } catch (SQLException rbEx) {
                    log.error("Failed to rollback batch transaction", rbEx);
                }
            }
            throw new DatabaseOperationException("Error executing JDBC batch insert on media_items", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    log.warn("Error closing connection after batch operation", closeEx);
                }
            }
        }
    }

    @Override
    public List<Product> saveAll(Iterable<? extends Product> entities) {
        List<Product> savedList = new ArrayList<>();
        for (Product product : entities) {
            savedList.add(save(product));
        }
        return savedList;
    }

    /**
     * Inspects media_items column metadata using ResultSetMetaData.
     */
    public Map<String, String> inspectMediaTableColumns() {
        String sql = "SELECT * FROM media_items WHERE 1=0";
        Map<String, String> columnInfo = new LinkedHashMap<>();
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                String colName = rsmd.getColumnName(i);
                String typeName = rsmd.getColumnTypeName(i);
                int size = rsmd.getColumnDisplaySize(i);
                columnInfo.put(colName, typeName + " (" + size + ")");
            }
            return columnInfo;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error inspecting ResultSetMetaData on media_items", e);
        }
    }

    /**
     * Advanced JDBC Transaction: Demonstrates Savepoints with partial rollback.
     * Inserts validProduct, establishes a Savepoint, attempts inserting faultyProduct (simulating failure),
     * catches failure, rolls back to Savepoint preserving validProduct, and commits.
     */
    public boolean demonstrateTransactionSavepoint(Product validProduct, Product faultyProduct) {
        Connection conn = null;
        Savepoint savepoint = null;
        String insertSql = "INSERT INTO media_items (title, media_type, category, director, release_year, era, country, language, duration, description, rating, image_url, imdb_id, imdb_url, click_count, watchlist_count, purchase_count, rating_count, price) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 0, 50, 0.0)";

        try {
            conn = connectionManager.getConnection();
            conn.setAutoCommit(false); // Demarcate transaction

            // Step 1: Insert valid product
            try (PreparedStatement ps1 = conn.prepareStatement(insertSql)) {
                populatePreparedStatement(ps1, validProduct);
                ps1.executeUpdate();
            }

            // Step 2: Establish Savepoint
            savepoint = conn.setSavepoint("Savepoint_After_Valid_Insert");
            log.info("Savepoint created: {}", savepoint.getSavepointName());

            // Step 3: Attempt secondary insertion (simulating failure if title is null or title is "FAULTY_TRIGGER")
            try (PreparedStatement ps2 = conn.prepareStatement(insertSql)) {
                if (faultyProduct == null || "FAULTY_TRIGGER".equals(faultyProduct.getTitle())) {
                    throw new SQLException("Simulated constraint violation: faulty item rejected");
                }
                populatePreparedStatement(ps2, faultyProduct);
                ps2.executeUpdate();
            } catch (SQLException simulatedError) {
                log.warn("Secondary insertion failed as planned: {}. Rolling back to Savepoint.", simulatedError.getMessage());
                // Partial rollback to Savepoint! (validProduct is preserved!)
                conn.rollback(savepoint);
            }

            // Step 4: Commit transaction containing the valid item
            conn.commit();
            log.info("Transaction committed successfully with valid item retained.");
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    log.error("Complete rollback failed", rbEx);
                }
            }
            throw new DatabaseOperationException("Transaction with Savepoint failed completely", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    log.warn("Failed closing connection after savepoint test", closeEx);
                }
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM media_items WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC DELETE on media_items ID " + id, e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM media_items";
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC count() on media_items", e);
        }
    }

    private void populatePreparedStatement(PreparedStatement ps, Product product) throws SQLException {
        ps.setString(1, product.getTitle() != null ? product.getTitle() : "Untitled");
        ps.setString(2, product.getMediaType() != null ? product.getMediaType().name() : "MOVIE");
        ps.setString(3, product.getCategory());
        ps.setString(4, product.getDirector());
        ps.setInt(5, product.getReleaseYear() != null ? product.getReleaseYear() : 2020);
        ps.setString(6, product.getEra());
        ps.setString(7, product.getCountry());
        ps.setString(8, product.getLanguage());
        ps.setString(9, product.getDuration());
        ps.setString(10, product.getDescription());
        ps.setDouble(11, product.getRating() != null ? product.getRating() : 8.0);
        ps.setString(12, product.getImageUrl());
        ps.setString(13, product.getImdbId());
        ps.setString(14, product.getImdbUrl());
    }

    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setTitle(rs.getString("title"));
        String typeStr = rs.getString("media_type");
        p.setMediaType(typeStr != null ? MediaType.valueOf(typeStr) : MediaType.MOVIE);
        p.setCategory(rs.getString("category"));
        p.setDirector(rs.getString("director"));
        p.setReleaseYear(rs.getInt("release_year"));
        p.setEra(rs.getString("era"));
        p.setCountry(rs.getString("country"));
        p.setLanguage(rs.getString("language"));
        p.setDuration(rs.getString("duration"));
        p.setDescription(rs.getString("description"));
        p.setRating(rs.getDouble("rating"));
        p.setImageUrl(rs.getString("image_url"));
        p.setImdbId(rs.getString("imdb_id"));
        p.setImdbUrl(rs.getString("imdb_url"));
        return p;
    }
}
