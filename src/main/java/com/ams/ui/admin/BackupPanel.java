package com.ams.ui.admin;

import com.ams.dao.SystemLogDAO;
import com.ams.db.AppConfig;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * "Backup database" use case. Shells out to `mysqldump` (path configured
 * in db.properties) to dump the whole database to a timestamped .sql
 * file. NOTE: mysqldump must be installed and reachable on whichever
 * lab PC runs the backup - typically the same machine as the MySQL
 * server itself.
 */
public class BackupPanel extends JPanel {

    private final DefaultListModelWrapper listWrapper = new DefaultListModelWrapper();
    private final JList<String> fileList = new JList<>(listWrapper.model);
    private final JLabel status = new JLabel(" ");

    public BackupPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Backup Database"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh List");
        refresh.addActionListener(e -> loadBackups());
        JButton backupNow = UIStyle.primaryButton("Backup Now");
        backupNow.addActionListener(e -> runBackup());
        actions.add(refresh);
        actions.add(backupNow);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(new JScrollPane(fileList), BorderLayout.CENTER);
        center.add(status, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JLabel info = new JLabel("<html>Backups are saved to: " + AppConfig.backupOutputDir() +
            "<br>Requires mysqldump to be installed and on PATH (or configured in db.properties).</html>");
        info.setForeground(UIStyle.TEXT_MUTED);
        add(info, BorderLayout.SOUTH);

        loadBackups();
    }

    private void loadBackups() {
        listWrapper.model.clear();
        try {
            Path dir = Paths.get(AppConfig.backupOutputDir());
            if (!Files.exists(dir)) return;
            try (Stream<Path> files = Files.list(dir)) {
                List<String> names = files.filter(p -> p.toString().endsWith(".sql"))
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
                for (String n : names) listWrapper.model.addElement(n);
            }
        } catch (IOException e) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Could not list backups: " + e.getMessage());
        }
    }

    private void runBackup() {
        status.setForeground(UIStyle.TEXT_MUTED);
        status.setText("Running backup...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            String errorMessage;
            String outputFile;

            @Override
            protected Boolean doInBackground() {
                try {
                    Path dir = Paths.get(AppConfig.backupOutputDir());
                    Files.createDirectories(dir);
                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                    Path outFile = dir.resolve("ams_backup_" + timestamp + ".sql");
                    outputFile = outFile.toString();

                    ProcessBuilder pb = new ProcessBuilder(
                        AppConfig.mysqldumpPath(),
                        "-h", AppConfig.dbHost(),
                        "-P", AppConfig.dbPort(),
                        "-u", AppConfig.dbUser(),
                        "-p" + AppConfig.dbPassword(),
                        AppConfig.dbName()
                    );
                    pb.redirectOutput(outFile.toFile());
                    pb.redirectErrorStream(false);
                    Process process = pb.start();
                    int exitCode = process.waitFor();
                    if (exitCode != 0) {
                        errorMessage = "mysqldump exited with code " + exitCode +
                            ". Check that mysqldump is installed and on PATH.";
                        return false;
                    }
                    return true;
                } catch (IOException | InterruptedException e) {
                    errorMessage = e.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        status.setForeground(UIStyle.SUCCESS);
                        status.setText("Backup completed: " + outputFile);
                        new SystemLogDAO().log(null, "Database backup created: " + outputFile);
                        loadBackups();
                    } else {
                        status.setForeground(UIStyle.DANGER);
                        status.setText("Backup failed: " + errorMessage);
                    }
                } catch (Exception e) {
                    status.setForeground(UIStyle.DANGER);
                    status.setText("Backup failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    /** Small helper so we don't need a separate top-level class just for the JList model. */
    private static class DefaultListModelWrapper {
        final DefaultListModel<String> model = new DefaultListModel<>();
    }
}
