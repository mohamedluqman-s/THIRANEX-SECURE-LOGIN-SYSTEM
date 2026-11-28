package com.thiranex.auth.util;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectivityTest {

    @Test
    void jdbcDriverAndDatabaseTablesShouldBeReady() throws Exception {
        Class<?> driverClass = Class.forName("com.mysql.cj.jdbc.Driver");
        assertNotNull(driverClass);

        try (Connection conn = DBConnection.getConnection()) {
            assertNotNull(conn);
            assertTrue(conn.isValid(3), "Database connection should be valid");

            try (PreparedStatement ps = conn.prepareStatement("SELECT DATABASE()");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("secure_login_system", rs.getString(1));
            }

            Set<String> tables = new HashSet<>();
            String tableQuery = "SELECT table_name FROM information_schema.tables WHERE table_schema = ?";
            try (PreparedStatement ps = conn.prepareStatement(tableQuery)) {
                ps.setString(1, "secure_login_system");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tables.add(rs.getString(1).toLowerCase());
                    }
                }
            }

            assertTrue(tables.contains("users"), "Missing table: users");
            assertTrue(tables.contains("password_reset_tokens"), "Missing table: password_reset_tokens");
            assertTrue(tables.contains("login_attempts"), "Missing table: login_attempts");
            assertTrue(tables.contains("remember_tokens"), "Missing table: remember_tokens");
        }
    }
}
