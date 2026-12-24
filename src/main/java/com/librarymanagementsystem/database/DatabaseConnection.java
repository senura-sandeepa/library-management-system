package com.librarymanagementsystem.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection implements ConnectionProvider {

    private static final Properties PROPERTIES = loadProperties();

    private static final String URL = resolve("DB_URL", "db.url",
            "jdbc:mysql://localhost:3306/library_management_system");
    private static final String USER = resolve("DB_USERNAME", "db.username", null);
    private static final String PASSWORD = resolve("DB_PASSWORD", "db.password", null);

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // Fall back to DriverManager service discovery if driver class is absent
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        loadFromClasspath(props, "application.properties");
        loadFromClasspath(props, "local.application.properties");
        return props;
    }

    private static void loadFromClasspath(Properties props, String filename) {
        try (InputStream in = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream(filename)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + filename, e);
        }
    }

    private static String resolve(String envKey, String propKey, String defaultValue) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env;
        }
        String prop = PROPERTIES.getProperty(propKey);
        if (prop != null && !prop.isBlank()) {
            return prop;
        }
        return defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        if (USER == null || PASSWORD == null) {
            throw new IllegalStateException(
                    "Database credentials are not configured. Set DB_USERNAME/DB_PASSWORD or application.properties."
            );
        }
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            if (URL.startsWith("jdbc:mysql:") && e.getMessage() != null
                    && e.getMessage().contains("No suitable driver")) {
                Properties info = new Properties();
                info.setProperty("user", USER);
                info.setProperty("password", PASSWORD);
                Connection direct = new com.mysql.cj.jdbc.Driver().connect(URL, info);
                if (direct != null) {
                    return direct;
                }
            }
            throw e;
        }
    }

    @Override
    public Connection openConnection() throws SQLException {
        return getConnection();
    }
}
