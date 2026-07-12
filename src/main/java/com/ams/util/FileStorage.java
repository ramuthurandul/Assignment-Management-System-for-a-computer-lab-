package com.ams.util;

import com.ams.db.AppConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Copies files the user picks (via JFileChooser) into the shared
 * storage folder configured in db.properties (storage.path), so every
 * lab PC sees the same files. Only the relative path is stored in the
 * database; the actual bytes live on the shared folder/network drive.
 */
public final class FileStorage {

    private static final DateTimeFormatter TS_FORMAT =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private FileStorage() { }

    /**
     * Copies sourceFile into {storage.path}/{subFolder}/ with a
     * timestamp prefix to avoid collisions, and returns the path that
     * should be stored in the DB (relative to the storage root).
     */
    public static String store(Path sourceFile, String subFolder) throws IOException {
        Path root = Paths.get(AppConfig.storagePath(), subFolder);
        Files.createDirectories(root);

        String timestamp = LocalDateTime.now().format(TS_FORMAT);
        String newName = timestamp + "_" + sourceFile.getFileName().toString();
        Path dest = root.resolve(newName);

        Files.copy(sourceFile, dest, StandardCopyOption.REPLACE_EXISTING);
        return subFolder + "/" + newName;
    }

    /** Resolves a relative path (as stored in the DB) to a full filesystem path. */
    public static Path resolve(String relativePath) {
        return Paths.get(AppConfig.storagePath(), relativePath);
    }

    public static boolean exists(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return false;
        return Files.exists(resolve(relativePath));
    }
}
