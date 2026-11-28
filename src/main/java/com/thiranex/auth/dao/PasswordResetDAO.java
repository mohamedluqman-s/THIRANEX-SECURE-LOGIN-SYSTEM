package com.thiranex.auth.dao;

import com.thiranex.auth.model.PasswordResetToken;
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
 * Manages single-use hashed password reset tokens.
 */
public class PasswordResetDAO {

    public static final int TOKEN_EXPIRY_MINUTES = 15;

    public void invalidateUnusedTokensForUser(long userId) throws SQLException {
        String sql = "UPDATE password_reset_tokens SET used = TRUE WHERE user_id = ? AND used = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    public void createToken(long userId, String tokenHash) throws SQLException {
        invalidateUnusedTokensForUser(userId);
        Timestamp expiresAt = Timestamp.from(Instant.now().plus(TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        String sql = "INSERT INTO password_reset_tokens (user_id, token_hash, expires_at, used) VALUES (?, ?, ?, FALSE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, tokenHash);
            ps.setTimestamp(3, expiresAt);
            ps.executeUpdate();
        }
    }

    public Optional<PasswordResetToken> findValidTokenByHash(String tokenHash) throws SQLException {
        String sql = "SELECT id, user_id, token_hash, expires_at, used, created_at "
                + "FROM password_reset_tokens "
                + "WHERE token_hash = ? AND used = FALSE AND expires_at > CURRENT_TIMESTAMP LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PasswordResetToken token = new PasswordResetToken();
                    token.setId(rs.getLong("id"));
                    token.setUserId(rs.getLong("user_id"));
                    token.setTokenHash(rs.getString("token_hash"));
                    token.setExpiresAt(rs.getTimestamp("expires_at"));
                    token.setUsed(rs.getBoolean("used"));
                    token.setCreatedAt(rs.getTimestamp("created_at"));
                    return Optional.of(token);
                }
            }
        }
        return Optional.empty();
    }

    public void markTokenUsed(long tokenId) throws SQLException {
        String sql = "UPDATE password_reset_tokens SET used = TRUE WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, tokenId);
            ps.executeUpdate();
        }
    }
}
