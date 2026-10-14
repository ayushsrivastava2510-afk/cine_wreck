package com.guvi.recommendation.jdbc;

import com.guvi.recommendation.exception.DatabaseOperationException;
import com.guvi.recommendation.model.MediaType;
import com.guvi.recommendation.model.Product;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Classes for Database Operations & JDBC Connectivity Core:
 * Directly implements GenericDatabaseOperations<Product, Long> using raw JDBC:
 * 1. Connection management via JdbcConnectionManager.
 * 2. Parameterized PreparedStatement to prevent SQL injection.
 * 3. Processing cursor rows using java.sql.ResultSet.
 * 4. Proper SQLException handling and resource cleanup (try-with-resources).
 */
@Repository
public class JdbcMediaDao implements GenericDatabaseOperations<Product, Long> {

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
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToProduct(rs));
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
        ps.setString(1, product.getTitle());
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
