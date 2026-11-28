package com.thiranex.auth.dao;

import com.thiranex.auth.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Tracks login attempts in MySQL to enforce brute-force throttling / rate limiting.
 */
public class LoginAttemptDAO {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final int LOCKOUT_WINDOW_MINUTES = 15;

    public void recordAttempt(String identifier, String ipAddress, boolean success) throws SQLException {
        String sql = "INSERT INTO login_attempts (identifier, ip_address, success) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifier);
            ps.setString(2, ipAddress);
            ps.setBoolean(3, success);
            ps.executeUpdate();
        }
    }

    public boolean isThrottled(String identifier, String ipAddress) throws SQLException {
        Timestamp windowStart = Timestamp.from(Instant.now().minus(LOCKOUT_WINDOW_MINUTES, ChronoUnit.MINUTES));
        String sql = "SELECT COUNT(*) FROM login_attempts "
                + "WHERE success = FALSE AND attempt_time >= ? "
                + "AND (identifier = ? OR ip_address = ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, windowStart);
            ps.setString(2, identifier);
            ps.setString(3, ipAddress);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) >= MAX_FAILED_ATTEMPTS;
                }
            }
        }
        return false;
    }

    public void clearRecentFailedAttempts(String identifier) throws SQLException {
        String sql = "DELETE FROM login_attempts WHERE identifier = ? AND success = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifier);
            ps.executeUpdate();
        }
    }
}
