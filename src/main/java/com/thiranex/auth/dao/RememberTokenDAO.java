package com.thiranex.auth.dao;

import com.thiranex.auth.model.RememberToken;
import com.thiranex.auth.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Manages persistent Remember-Me tokens using selector + SHA-256 hashed validator.
 */
public class RememberTokenDAO {

    public static final int REMEMBER_DAYS = 14;

    public void createToken(long userId, String selector, String validatorHash) throws SQLException {
        Timestamp expiresAt = Timestamp.from(Instant.now().plus(REMEMBER_DAYS, ChronoUnit.DAYS));
        String sql = "INSERT INTO remember_tokens (user_id, selector, validator_hash, expires_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, selector);
            ps.setString(3, validatorHash);
            ps.setTimestamp(4, expiresAt);
            ps.executeUpdate();
        }
    }

    public Optional<RememberToken> findValidBySelector(String selector) throws SQLException {
        String sql = "SELECT id, user_id, selector, validator_hash, expires_at, created_at "
                + "FROM remember_tokens WHERE selector = ? AND expires_at > CURRENT_TIMESTAMP LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selector);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RememberToken token = new RememberToken();
                    token.setId(rs.getLong("id"));
                    token.setUserId(rs.getLong("user_id"));
                    token.setSelector(rs.getString("selector"));
                    token.setValidatorHash(rs.getString("validator_hash"));
                    token.setExpiresAt(rs.getTimestamp("expires_at"));
                    token.setCreatedAt(rs.getTimestamp("created_at"));
                    return Optional.of(token);
                }
            }
        }
        return Optional.empty();
    }

    public void rotateValidator(long tokenId, String newValidatorHash) throws SQLException {
        Timestamp newExpiry = Timestamp.from(Instant.now().plus(REMEMBER_DAYS, ChronoUnit.DAYS));
        String sql = "UPDATE remember_tokens SET validator_hash = ?, expires_at = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newValidatorHash);
            ps.setTimestamp(2, newExpiry);
            ps.setLong(3, tokenId);
            ps.executeUpdate();
        }
    }

    public void deleteBySelector(String selector) throws SQLException {
        String sql = "DELETE FROM remember_tokens WHERE selector = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selector);
            ps.executeUpdate();
        }
    }

    public void deleteAllForUser(long userId) throws SQLException {
        String sql = "DELETE FROM remember_tokens WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }
}
