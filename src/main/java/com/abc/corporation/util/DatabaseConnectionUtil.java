package com.abc.corporation.util;

import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class for database connections and jOOQ context.
 */
public class DatabaseConnectionUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionUtil.class);
    private static final Properties props = new Properties();
    
    static {
        try (InputStream is = DatabaseConnectionUtil.class
                .getClassLoader().getResourceAsStream("database.properties")) {
            if (is == null) {
                throw new IllegalStateException("database.properties not found");
            }
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database properties", e);
        }
    }
    
    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }
    
    private static String resolve(String propKey, String envKey) {
        // Resolution order: System property -> Env var -> properties file
        String sys = System.getProperty(envKey);
        String env = System.getenv(envKey);
        String file = props.getProperty(propKey);
        String value = firstNonEmpty(sys, env, file);
        if (value == null) {
            logger.warn("DB config '{}'/'{}' is not set; relying on defaults", propKey, envKey);
        }
        return value;
    }
    
    /**
     * Get a database connection.
     */
    public static Connection getConnection() throws SQLException {
        try {
            String driver = resolve("db.driver", "DB_DRIVER");
            String url = resolve("db.url", "DB_URL");
            String user = resolve("db.username", "DB_USERNAME");
            String pass = resolve("db.password", "DB_PASSWORD");
            if (driver != null) {
                Class.forName(driver);
            }
            if (logger.isDebugEnabled()) {
                logger.debug("Connecting to DB url={} user={} (driver={})", url, user, driver);
            }
            return DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver not found", e);
        }
    }
    
    /**
     * Get a jOOQ DSLContext.
     */
    public static DSLContext getDSLContext() throws SQLException {
        Connection connection = getConnection();
        return DSL.using(connection, SQLDialect.MYSQL);
    }
    
    public static String getDbUrl() {
        return resolve("db.url", "DB_URL");
    }
    
    public static String getDbUsername() {
        return resolve("db.username", "DB_USERNAME");
    }
    
    public static String getDbPassword() {
        return resolve("db.password", "DB_PASSWORD");
    }
}



