package com.hiretrack.util;

import com.hiretrack.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton that loads JDBC settings from config.properties and hands out
 * {@link Connection} instances. One shared configuration object for the app.
 */
public final class DBConnection {

    private static volatile DBConnection instance;

    private final String url;
    private final String username;
    private final String password;
    private final String driverClassName;

    private DBConnection() {
        Properties props = loadProperties();
        this.url = require(props, "db.url");
        this.username = require(props, "db.username");
        this.password = props.getProperty("db.password", "");
        this.driverClassName = require(props, "db.driver");
        warnIfPasswordNotConfigured(this.password);
        registerDriver();
    }

    private static void warnIfPasswordNotConfigured(String password) {
        if (password == null || password.isBlank()
                || "your_password_here".equals(password)
                || "REPLACE_WITH_YOUR_MYSQL_PASSWORD".equals(password)) {
            throw new DatabaseException("""
                    db.password is not set. Edit src/main/resources/config.properties \
                    with your real MySQL root password, then run: mvn compile""");
        }
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Opens a new JDBC connection. Caller must close it (try-with-resources).
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DatabaseException(buildConnectionErrorMessage(e), e);
        }
    }

    /** Verifies JDBC settings; call at app startup for a clear error message. */
    public void testConnection() {
        try (Connection conn = getConnection()) {
            if (!conn.isValid(3)) {
                throw new DatabaseException("Connection obtained but isValid(3) returned false");
            }
        } catch (SQLException e) {
            throw new DatabaseException(buildConnectionErrorMessage(e), e);
        }
    }

    private static String buildConnectionErrorMessage(SQLException e) {
        String hint = """
                Cannot connect to MySQL. Fix:
                  1. Start MySQL Server (Services → MySQL80 → Running)
                  2. Edit src/main/resources/config.properties — set db.password to YOUR MySQL root password
                  3. Run: mysql -u root -p < src/main/resources/schema.sql
                  4. Rebuild: mvn compile
                """;
        return hint.strip() + " MySQL says: " + e.getMessage();
    }

    public String getUrl() {
        return url;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new DatabaseException(
                        "config.properties not found on classpath (src/main/resources)");
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new DatabaseException("Failed to load config.properties", e);
        }
    }

    private static String require(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DatabaseException("Missing or empty configuration key: " + key);
        }
        return value.trim();
    }

    private void registerDriver() {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("JDBC driver not found: " + driverClassName, e);
        }
    }
}
