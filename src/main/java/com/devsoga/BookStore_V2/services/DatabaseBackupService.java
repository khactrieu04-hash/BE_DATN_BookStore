package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.DatabaseBackupRequest;
import com.devsoga.BookStore_V2.dtos.requests.DatabaseRestoreRequest;
import com.devsoga.BookStore_V2.dtos.responses.DatabaseBackupResponse;
import com.devsoga.BookStore_V2.dtos.responses.DatabaseRestoreResponse;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class DatabaseBackupService {

    @Value("${spring.datasource.url}")
    private String databaseUrl;

    @Value("${spring.datasource.username}")
    private String databaseUsername;

    @Value("${spring.datasource.password}")
    private String databasePassword;

    @Value("${backup.directory:./backups}")
    private String backupDirectory;

    @Value("${backup.mysqldump.path:mysqldump}")
    private String mysqldumpPath;

    @Value("${backup.mysql.path:mysql}")
    private String mysqlPath;

    @Value("${backup.retention.days:30}")
    private int retentionDays;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public BaseRespone createBackup(DatabaseBackupRequest request) {
        try {
            String backupId = UUID.randomUUID().toString();
            String timestamp = LocalDateTime.now().format(dateFormatter);
            String fileName = String.format("%s_%s.sql", request.getBackupName().replaceAll("[^a-zA-Z0-9]", "_"), timestamp);
            
            DatabaseBackupResponse response = new DatabaseBackupResponse();
            response.setBackupId(backupId);
            response.setBackupName(request.getBackupName());
            response.setFileName(fileName);
            response.setDescription(request.getDescription());
            response.setCreatedAt(LocalDateTime.now());
            response.setIncludeData(request.isIncludeData());
            response.setIncludeSchema(request.isIncludeSchema());
            response.setTables(request.getTables());
            response.setStatus("IN_PROGRESS");

            // Execute backup asynchronously
            CompletableFuture.runAsync(() -> executeBackup(request, fileName, response));

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Backup started successfully");
            baseResponse.setData(response);
            return baseResponse;

        } catch (Exception e) {
            log.error("Error creating backup", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to start backup: " + e.getMessage());
            return baseResponse;
        }
    }

    private void executeBackup(DatabaseBackupRequest request, String fileName, DatabaseBackupResponse response) {
        try {
            // Extract database name from URL
            String dbName = extractDatabaseName(databaseUrl);
            
            // Ensure backup directory exists
            Path backupDir = Paths.get(backupDirectory);
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }

            // Build mysqldump command
            List<String> command = buildBackupCommand(dbName, fileName, request);
            
            // Execute the command
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Wait for completion
            boolean finished = process.waitFor(10, TimeUnit.MINUTES);
            
            if (finished && process.exitValue() == 0) {
                Path backupFile = backupDir.resolve(fileName);
                long fileSize = Files.exists(backupFile) ? Files.size(backupFile) : 0;
                
                response.setFileSizeBytes(fileSize);
                response.setStatus("SUCCESS");
                log.info("Backup completed successfully: {}", fileName);
            } else {
                response.setStatus("FAILED");
                response.setErrorMessage("Backup process failed or timed out");
                log.error("Backup failed for file: {}", fileName);
            }

        } catch (Exception e) {
            response.setStatus("FAILED");
            response.setErrorMessage(e.getMessage());
            log.error("Backup execution failed", e);
        }
    }

    public BaseRespone restoreDatabase(DatabaseRestoreRequest request) {
        try {
            String restoreId = UUID.randomUUID().toString();
            long startTime = System.currentTimeMillis();
            
            DatabaseRestoreResponse response = new DatabaseRestoreResponse();
            response.setRestoreId(restoreId);
            response.setBackupFileName(request.getBackupFileName());
            response.setRestoredAt(LocalDateTime.now());
            response.setStatus("IN_PROGRESS");

            // Verify backup file exists
            Path backupFile = Paths.get(backupDirectory, request.getBackupFileName());
            if (!Files.exists(backupFile)) {
                BaseRespone baseResponse = new BaseRespone();
                baseResponse.setStatusCode(404);
                baseResponse.setMessage("Backup file not found: " + request.getBackupFileName());
                return baseResponse;
            }

            // Execute restore
            executeRestore(request, backupFile, response, startTime);

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Database restore completed");
            baseResponse.setData(response);
            return baseResponse;

        } catch (Exception e) {
            log.error("Error restoring database", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to restore database: " + e.getMessage());
            return baseResponse;
        }
    }

    private void executeRestore(DatabaseRestoreRequest request, Path backupFile, DatabaseRestoreResponse response, long startTime) {
        try {
            String dbName = extractDatabaseName(databaseUrl);
            
            // Build mysql restore command
            List<String> command = buildRestoreCommand(dbName, backupFile.toString(), request);
            
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            boolean finished = process.waitFor(15, TimeUnit.MINUTES);
            long executionTime = System.currentTimeMillis() - startTime;
            
            if (finished && process.exitValue() == 0) {
                response.setStatus("SUCCESS");
                response.setExecutionTimeMs(executionTime);
                log.info("Database restore completed successfully from: {}", request.getBackupFileName());
            } else {
                response.setStatus("FAILED");
                response.setErrorMessage("Restore process failed or timed out");
                response.setExecutionTimeMs(executionTime);
                log.error("Database restore failed from: {}", request.getBackupFileName());
            }

        } catch (Exception e) {
            response.setStatus("FAILED");
            response.setErrorMessage(e.getMessage());
            response.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            log.error("Database restore execution failed", e);
        }
    }

    public BaseRespone listBackups() {
        try {
            Path backupDir = Paths.get(backupDirectory);
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }

            List<DatabaseBackupResponse> backups = new ArrayList<>();
            
            Files.list(backupDir)
                .filter(path -> path.toString().endsWith(".sql"))
                .forEach(path -> {
                    try {
                        DatabaseBackupResponse backup = new DatabaseBackupResponse();
                        backup.setFileName(path.getFileName().toString());
                        backup.setFileSizeBytes(Files.size(path));
                        backup.setCreatedAt(LocalDateTime.ofInstant(
                            Files.getLastModifiedTime(path).toInstant(),
                            TimeZone.getDefault().toZoneId()
                        ));
                        backup.setStatus("SUCCESS");
                        backups.add(backup);
                    } catch (IOException e) {
                        log.warn("Error reading backup file info: {}", path, e);
                    }
                });

            // Sort by creation date descending
            backups.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Backup list retrieved successfully");
            baseResponse.setData(backups);
            return baseResponse;

        } catch (Exception e) {
            log.error("Error listing backups", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to list backups: " + e.getMessage());
            return baseResponse;
        }
    }

    public BaseRespone deleteBackup(String fileName) {
        try {
            Path backupFile = Paths.get(backupDirectory, fileName);
            
            if (!Files.exists(backupFile)) {
                BaseRespone baseResponse = new BaseRespone();
                baseResponse.setStatusCode(404);
                baseResponse.setMessage("Backup file not found: " + fileName);
                return baseResponse;
            }

            Files.delete(backupFile);

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Backup deleted successfully: " + fileName);
            return baseResponse;

        } catch (Exception e) {
            log.error("Error deleting backup", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to delete backup: " + e.getMessage());
            return baseResponse;
        }
    }

    /**
     * Delete multiple backup files and return per-file status
     */
    public BaseRespone deleteBackups(java.util.List<String> fileNames) {
        try {
            Map<String, String> results = new java.util.LinkedHashMap<>();
            for (String fileName : fileNames) {
                try {
                    Path backupFile = Paths.get(backupDirectory, fileName);
                    if (!Files.exists(backupFile)) {
                        results.put(fileName, "NOT_FOUND");
                        continue;
                    }
                    Files.delete(backupFile);
                    results.put(fileName, "DELETED");
                } catch (Exception e) {
                    log.warn("Failed to delete backup {}: {}", fileName, e.getMessage());
                    results.put(fileName, "ERROR: " + e.getMessage());
                }
            }

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Bulk delete completed");
            baseResponse.setData(results);
            return baseResponse;
        } catch (Exception e) {
            log.error("Error during bulk delete", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to delete backups: " + e.getMessage());
            return baseResponse;
        }
    }

    public void cleanupOldBackups() {
        try {
            Path backupDir = Paths.get(backupDirectory);
            if (!Files.exists(backupDir)) {
                return;
            }

            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
            
            Files.list(backupDir)
                .filter(path -> path.toString().endsWith(".sql"))
                .filter(path -> {
                    try {
                        LocalDateTime fileDate = LocalDateTime.ofInstant(
                            Files.getLastModifiedTime(path).toInstant(),
                            TimeZone.getDefault().toZoneId()
                        );
                        return fileDate.isBefore(cutoffDate);
                    } catch (IOException e) {
                        return false;
                    }
                })
                .forEach(path -> {
                    try {
                        Files.delete(path);
                        log.info("Deleted old backup: {}", path.getFileName());
                    } catch (IOException e) {
                        log.warn("Failed to delete old backup: {}", path, e);
                    }
                });

        } catch (Exception e) {
            log.error("Error during backup cleanup", e);
        }
    }

    private List<String> buildBackupCommand(String dbName, String fileName, DatabaseBackupRequest request) {
        List<String> command = new ArrayList<>();
        command.add(mysqldumpPath);
        command.add("-h");
        command.add("localhost");
        command.add("-u");
        command.add(databaseUsername);
        
        if (databasePassword != null && !databasePassword.isEmpty()) {
            command.add("-p" + databasePassword);
        }
        
        if (!request.isIncludeData()) {
            command.add("--no-data");
        }
        
        if (!request.isIncludeSchema()) {
            command.add("--no-create-info");
        }
        
        command.add("--single-transaction");
        command.add("--routines");
        command.add("--triggers");
        command.add("--result-file=" + Paths.get(backupDirectory, fileName).toString());
        
        command.add(dbName);
        
        // Add specific tables if specified
        if (request.getTables() != null && request.getTables().length > 0) {
            command.addAll(Arrays.asList(request.getTables()));
        }
        
        return command;
    }

    private List<String> buildRestoreCommand(String dbName, String filePath, DatabaseRestoreRequest request) {
        List<String> command = new ArrayList<>();
        command.add(mysqlPath);
        command.add("-h");
        command.add("localhost");
        command.add("-u");
        command.add(databaseUsername);
        
        if (databasePassword != null && !databasePassword.isEmpty()) {
            command.add("-p" + databasePassword);
        }
        
        command.add(dbName);
        command.add("-e");
        command.add("source " + filePath);
        
        return command;
    }

    private String extractDatabaseName(String url) {
        // Extract database name from JDBC URL
        // jdbc:mysql://localhost:3306/bookstoredb?...
        String[] parts = url.split("/");
        if (parts.length >= 4) {
            String dbPart = parts[3];
            int questionMark = dbPart.indexOf('?');
            return questionMark > 0 ? dbPart.substring(0, questionMark) : dbPart;
        }
        return "bookstoredb"; // fallback
    }
}