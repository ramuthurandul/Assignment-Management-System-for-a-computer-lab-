package com.ams.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads db.properties once at startup and exposes the values used
 * throughout the app (JDBC connection info, shared storage path,
 * mysqldump location for backups).
 *
 * Lookup order for the properties file:
 *   1. ./config/db.properties (next to the jar - the normal lab setup)
 *   2. ./db.properties         (fallback if run from inside config/)
 */
public final class AppConfig {

    private static final Properties props = new Properties();
    private static boolean loaded = false;

    private AppConfig() { }

    public static synchronized void load() {
        if (loaded) return;
        String[] candidates = { "config/db.properties", "db.properties" };
        boolean found = false;
        for (String path : candidates) {
            try (InputStream in = new FileInputStream(path)) {
                props.load(in);
                found = true;
                break;
            } catch (IOException ignored) {
                // try next candidate
            }
        }
        if (!found) {
            throw new RuntimeException(
                "Could not find config/db.properties. Make sure it is in the " +
                "same folder you launch the application from.");
        }
        loaded = true;
    }

    public static String get(String key, String defaultValue) {
        load();
        return props.getProperty(key, defaultValue);
    }

    public static String jdbcUrl() {
        load();
        String host = props.getProperty("db.host", "localhost");
        String port = props.getProperty("db.port", "3306");
        String name = props.getProperty("db.name", "ams_db");
        return "jdbc:mysql://" + host + ":" + port + "/" + name +
               "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    }

    public static String dbUser() {
        return get("db.user", "root");
    }

    public static String dbPassword() {
        return get("db.password", "");
    }

    public static String storagePath() {
        return get("storage.path", "./ams_files");
    }

    public static String mysqldumpPath() {
        return get("backup.mysqldump.path", "mysqldump");
    }

    public static String backupOutputDir() {
        return get("backup.output.dir", "./backups");
    }

    public static String dbHost() {
        return get("db.host", "localhost");
    }

    public static String dbPort() {
        return get("db.port", "3306");
    }

    public static String dbName() {
        return get("db.name", "ams_db");
    }
}
