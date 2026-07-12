package com.ams.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens a fresh JDBC connection per call. For a small school-lab
 * deployment (a handful of concurrent users) this simple approach is
 * plenty - no connection pool needed. Every DAO method opens a
 * connection in a try-with-resources block and closes it right away.
 */
public final class DBConnection {

    private DBConnection() { }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "MySQL JDBC driver not found on the classpath. " +
                "Make sure mysql-connector-j is bundled in the jar.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            AppConfig.jdbcUrl(), AppConfig.dbUser(), AppConfig.dbPassword());
    }
}
