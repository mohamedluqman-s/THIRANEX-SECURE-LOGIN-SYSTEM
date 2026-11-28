package com.thiranex.auth.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized MySQL connection pool manager using HikariCP.
 * Reads configuration from environment variables first, then db.properties on the classpath.
 */
public final class DBConnection {

    private static volatile HikariDataSource dataSource;
    private static volatile boolean devMode = false;

    private DBConnection() {
    }

    private static synchronized void initDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }

        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // Fall back to environment variables or defaults
        }

        String url = resolveConfig("DB_URL", props, "db.url",
                "jdbc:mysql://localhost:3306/secure_login_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String user = resolveConfig("DB_USER", props, "db.user", "root");
        String password = resolveConfig("DB_PASSWORD", props, "db.password", "");
        String devFlag = resolveConfig("APP_DEV_MODE", props, "app.devMode", "false");
        devMode = Boolean.parseBoolean(devFlag);

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(5000);
        config.setIdleTimeout(300000);
        config.setMaxLifetime(1200000);
        config.setPoolName("SecureLoginPool");

        dataSource = new HikariDataSource(config);
    }

    private static String resolveConfig(String envKey, Properties props, String propKey, String defaultVal) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = props.getProperty(propKey);
        if (propVal != null) {
            return propVal.trim();
        }
        return defaultVal;
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            initDataSource();
        }
        return dataSource.getConnection();
    }

    public static boolean isDevMode() {
        if (dataSource == null) {
            Properties props = new Properties();
            try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException ignored) {
            }
            return Boolean.parseBoolean(resolveConfig("APP_DEV_MODE", props, "app.devMode", "false"));
        }
        return devMode;
    }

    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            dataSource = null;
        }
    }
}
