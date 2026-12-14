package com.hcltech.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DbConfig {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = DbConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                PROPS.load(is);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load db.properties: " + e.getMessage());
        }
    }

    private DbConfig() {}

    public static Connection getConnection() throws SQLException {
        String url = resolve("DB_URL", "db.url");
        String user = resolve("DB_USER", "db.username");
        String pass = resolve("DB_PASS", "db.password");

        if (url == null || user == null || pass == null) {
            throw new IllegalStateException("Missing DB configuration in db.properties or environment variables");
        }
        return DriverManager.getConnection(url, user, pass);
    }

    private static String resolve(String envKey, String propKey) {
        String envVal = System.getenv(envKey);
        return (envVal != null && !envVal.isBlank()) ? envVal : PROPS.getProperty(propKey);
    }
}