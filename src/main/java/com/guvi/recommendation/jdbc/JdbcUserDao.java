package com.guvi.recommendation.jdbc;

import com.guvi.recommendation.exception.DatabaseOperationException;
import com.guvi.recommendation.model.User;
import com.guvi.recommendation.model.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

/**
 * Classes for Database Operations & JDBC Connectivity Core:
 * Directly queries user entities using raw JDBC PreparedStatement, ResultSet,
 * Batch updates, and ResultSetMetaData.
 */
@Repository
public class JdbcUserDao implements GenericDatabaseOperations<User, Long> {

    private static final Logger log = LoggerFactory.getLogger(JdbcUserDao.class);
    private final JdbcConnectionManager connectionManager;

    public JdbcUserDao(JdbcConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, name, email, role, avatar_url FROM users WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC query findById(" + id + ") on users", e);
        }
    }

    public Optional<User> findByName(String name) {
        String sql = "SELECT id, name, email, role, avatar_url FROM users WHERE name = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC query findByName(" + name + ") on users", e);
        }
    }

    public Optional<User> findByUsername(String username) {
        return findByName(username);
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, name, email, role, avatar_url FROM users ORDER BY id ASC";
        List<User> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.setFetchSize(20);
            try (ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(mapRowToUser(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC query findAll() on users", e);
        }
    }

    @Override
    public User save(User user) {
        GenericDatabaseOperations.validateEntity(user);

        if (user.getId() == null) {
            String sql = "INSERT INTO users (name, email, role, avatar_url) VALUES (?, ?, ?, ?)";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getRole() != null ? user.getRole().name() : "USER");
                ps.setString(4, user.getAvatarUrl());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        user.setId(keys.getLong(1));
                    }
                }
                return user;
            } catch (SQLException e) {
                throw new DatabaseOperationException("Error executing JDBC INSERT into users", e);
            }
        } else {
            String sql = "UPDATE users SET name = ?, email = ?, role = ?, avatar_url = ? WHERE id = ?";
            try (Connection conn = connectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getRole() != null ? user.getRole().name() : "USER");
                ps.setString(4, user.getAvatarUrl());
                ps.setLong(5, user.getId());
                ps.executeUpdate();
                return user;
            } catch (SQLException e) {
                throw new DatabaseOperationException("Error executing JDBC UPDATE on users", e);
            }
        }
    }

    @Override
    public int[] saveBatch(List<? extends User> entities) {
        if (entities == null || entities.isEmpty()) {
            return new int[0];
        }

        String sql = "INSERT INTO users (name, email, role, avatar_url) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = connectionManager.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (User user : entities) {
                    ps.setString(1, user.getName());
                    ps.setString(2, user.getEmail());
                    ps.setString(3, user.getRole() != null ? user.getRole().name() : "USER");
                    ps.setString(4, user.getAvatarUrl());
                    ps.addBatch();
                }

                int[] updateCounts = ps.executeBatch();
                conn.commit();
                log.info("JDBC Batch insert completed for {} users.", updateCounts.length);
                return updateCounts;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    log.error("Failed to rollback users batch", rbEx);
                }
            }
            throw new DatabaseOperationException("Error executing batch insert on users", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    log.warn("Error closing connection after user batch", closeEx);
                }
            }
        }
    }

    @Override
    public List<User> saveAll(Iterable<? extends User> entities) {
        List<User> list = new ArrayList<>();
        for (User u : entities) {
            list.add(save(u));
        }
        return list;
    }

    /**
     * Inspects users table schema using ResultSetMetaData.
     */
    public Map<String, String> inspectUserTableColumns() {
        String sql = "SELECT * FROM users WHERE 1=0";
        Map<String, String> columnInfo = new LinkedHashMap<>();
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData rsmd = rs.getMetaData();
            int count = rsmd.getColumnCount();
            for (int i = 1; i <= count; i++) {
                columnInfo.put(rsmd.getColumnName(i), rsmd.getColumnTypeName(i) + " (" + rsmd.getColumnDisplaySize(i) + ")");
            }
            return columnInfo;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error inspecting ResultSetMetaData on users table", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC DELETE on users ID " + id, e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = connectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
            return 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error executing JDBC count() on users", e);
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        String roleStr = rs.getString("role");
        u.setRole(roleStr != null ? UserRole.valueOf(roleStr) : UserRole.USER);
        u.setAvatarUrl(rs.getString("avatar_url"));
        return u;
    }
}
