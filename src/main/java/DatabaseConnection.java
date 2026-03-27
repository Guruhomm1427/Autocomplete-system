package com.example.autocomplete;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

public class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/sentence_builder?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final String PROPERTIES_FILE = "db.properties";

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties properties = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (Exception ignored) {
            // Fall back to defaults if the properties file is missing.
        }

        url = firstNonBlank(
                System.getenv("SB_DB_URL"),
                properties.getProperty("db.url"),
                DEFAULT_URL
        );
        user = firstNonBlank(
                System.getenv("SB_DB_USER"),
                properties.getProperty("db.user"),
                DEFAULT_USER
        );
        password = firstNonBlank(
                System.getenv("SB_DB_PASSWORD"),
                properties.getProperty("db.password"),
                DEFAULT_PASSWORD
        );
    }

    private DatabaseConnection() {
    }

    public static Connection connect() throws java.sql.SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    public static boolean isConfigured() {
        try {
            connect().close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
